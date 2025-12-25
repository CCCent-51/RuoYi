package com.ruoyi.system.service.impl;

import com.ruoyi.common.core.domain.PageResult;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.domain.dto.StepDTO;
import com.ruoyi.system.domain.dto.StepRawDTO;
import com.ruoyi.system.domain.dto.TrackDataDTO;
import com.ruoyi.system.domain.dto.TrackQueryDTO;
import com.ruoyi.system.mapper.TrackDataMapper;
import com.ruoyi.system.service.ITrackDataService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 追踪数据服务实现类
 * 核心功能：分页查询、删除、清空数据，保证历史数据和最新数据完整展示
 *
 * @author 开发者
 * @date 2025-12-25
 */
@Slf4j
@Service
public class TrackDataServiceImpl implements ITrackDataService {

    @Resource
    private TrackDataMapper trackDataMapper;

    /**
     * 分页查询追踪数据
     *
     * @param query 查询条件
     * @return 分页结果
     */
    @Override
    public PageResult<TrackDataDTO> pageQuery(TrackQueryDTO query) {
        // 参数校验
        if (query == null) {
            log.warn("分页查询追踪数据：查询条件为空");
            return new PageResult<>();
        }

        try {
            // 1. 计算分页偏移量（防止负数）
            int pageNum = Optional.ofNullable(query.getPageNum()).orElse(1);
            int pageSize = Optional.ofNullable(query.getPageSize()).orElse(10);
            query.setOffset(Math.max((pageNum - 1) * pageSize, 0));

            // 2. 查询分页数据
            List<TrackDataDTO> trackDataList = trackDataMapper.queryTrackData(query);
            log.info("分页查询追踪数据：查询到{}条数据", CollectionUtils.isEmpty(trackDataList) ? 0 : trackDataList.size());

            // 3. 优化步骤数据（去重+排序，保证展示最新+完整的历史数据）
            optimizeStepData(trackDataList);

            // 4. 查询总条数
            Long total = trackDataMapper.countTrackData(query);

            // 5. 构建分页结果
            PageResult<TrackDataDTO> result = new PageResult<>();
            result.setRecords(trackDataList);
            result.setTotal(Optional.ofNullable(total).orElse(0L));
            result.setPageNum(pageNum);
            result.setPageSize(pageSize);

            return result;
        } catch (Exception e) {
            log.error("分页查询追踪数据失败", e);
            throw new RuntimeException("查询追踪数据失败：" + e.getMessage());
        }
    }

    /**
     * 优化步骤数据：
     * 1. 去重：按页面名称去重，保留最新数据
     * 2. 排序：按页面名称/访问顺序排序，保证展示顺序合理
     * 3. 空值处理：防止空指针
     *
     * @param trackList 追踪数据列表
     */
    private void optimizeStepData(List<TrackDataDTO> trackList) {
        if (CollectionUtils.isEmpty(trackList)) {
            return;
        }

        for (TrackDataDTO dto : trackList) {
            List<StepRawDTO> stepRawDTOS = dto.getStepsRaw();
            if (CollectionUtils.isEmpty(stepRawDTOS)) {
                dto.setSteps(new ArrayList<>()); // 空列表，避免null
                continue;
            }

            // 1. 按pageName分组，收集该页面的所有历史数据（不去重）
            Map<String, List<Map<String, String>>> pageDataMap = new LinkedHashMap<>();

            for (StepRawDTO rawStep  : stepRawDTOS) {
                if (rawStep == null || StringUtils.isEmpty(rawStep.getPageName())) {
                    continue;
                }

                Map<String, String> filteredData = rawStep.getData().entrySet().stream()
                        .filter(entry -> !entry.getKey().startsWith("_"))
                        .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

                // 将单条过滤后的数据添加到对应pageName的列表中
                pageDataMap.computeIfAbsent(rawStep.getPageName(), k -> new ArrayList<>())
                        .add(filteredData);
            }

            // 2. 重新构建StepDTO列表（保留所有页面的完整历史数据）
            List<StepDTO> optimizedSteps = new ArrayList<>();
            for (Map.Entry<String, List<Map<String, String>>> entry : pageDataMap.entrySet()) {
                StepDTO stepDTO = new StepDTO();
                stepDTO.setPageName(entry.getKey());
                stepDTO.setData(entry.getValue()); // 该页面的所有历史数据（含最新）
                optimizedSteps.add(stepDTO);
            }

            // 3. 按页面名称排序（可选，保持展示顺序一致）
            optimizedSteps.sort(Comparator.comparing(StepDTO::getPageName, String.CASE_INSENSITIVE_ORDER));

            // 4. 回写优化后的步骤（含所有历史数据）
            dto.setSteps(optimizedSteps);
            dto.setStepsRaw(new ArrayList<>());
        }
    }

    /**
     * 清空所有数据
     */
    @Override
    public void clearAll() {
        try {
            log.info("开始清空所有追踪数据");
            trackDataMapper.deleteAllUserSession();
            log.info("清空所有追踪数据成功");
        } catch (Exception e) {
            log.error("清空所有追踪数据失败", e);
            throw new RuntimeException("清空数据失败：" + e.getMessage());
        }
    }

    /**
     * 批量删除数据
     *
     * @param sessionIds 会话ID列表
     */
    @Override
    public void deleteByIds(List<String> sessionIds) {
        // 参数校验
        if (CollectionUtils.isEmpty(sessionIds)) {
            log.warn("批量删除追踪数据：会话ID列表为空");
            return;
        }

        try {
            log.info("批量删除追踪数据：会话ID列表={}", sessionIds);
            trackDataMapper.deleteUserSessionByIds(sessionIds);
            log.info("批量删除追踪数据成功：共删除{}条", sessionIds.size());
        } catch (Exception e) {
            log.error("批量删除追踪数据失败", e);
            throw new RuntimeException("删除数据失败：" + e.getMessage());
        }
    }
}