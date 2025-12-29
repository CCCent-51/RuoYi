package com.ruoyi.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.domain.PageResult;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.domain.Fish;
import com.ruoyi.system.domain.UserSession;
import com.ruoyi.system.domain.dto.StepDTO;
import com.ruoyi.system.domain.dto.StepRawDTO;
import com.ruoyi.system.domain.dto.TrackDataDTO;
import com.ruoyi.system.domain.dto.TrackQueryDTO;
import com.ruoyi.system.mapper.TrackDataMapper;
import com.ruoyi.system.mapper.UserSessionMapper;
import com.ruoyi.system.service.ITrackDataService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.Comparator;
import java.util.stream.Collectors;

/**
 * 追踪数据服务实现类（优化版）
 * 核心功能：分页查询、删除、清空数据，保证历史数据和最新数据完整展示
 * 优化点：性能提升、稳定性增强、代码更规范、可维护性更高
 *
 * @author 开发者
 * @date 2025-12-25
 */
@Slf4j
@Service
public class TrackDataServiceImpl implements ITrackDataService {

    @Resource
    private TrackDataMapper trackDataMapper;

    @Autowired
    private UserSessionMapper userSessionMapper;

    /**
     * 分页查询追踪数据
     *
     * @param query 查询条件
     * @return 分页结果
     */
    @Override
    public PageResult<TrackDataDTO> pageQuery(TrackQueryDTO query) {
        // 1. 参数校验：查询条件为空，返回空分页结果
        if (ObjectUtils.isEmpty(query)) {
            log.warn("分页查询追踪数据：查询条件为空，返回空结果");
            return new PageResult<>();
        }

        try {
            // 2. 计算分页偏移量（防止负数，提取公共方法，便于复用）
            int pageNum = query.getPageNum() == null ? 1 : query.getPageNum();
            int pageSize = query.getPageSize() == null ? 10 : query.getPageSize();
            int offset = calculatePageOffset(pageNum, pageSize);
            query.setOffset(offset);

            // 3. 查询分页数据
            List<TrackDataDTO> trackDataList = trackDataMapper.queryTrackData(query);
            int dataCount = CollectionUtils.isEmpty(trackDataList) ? 0 : trackDataList.size();
            log.info("分页查询追踪数据：查询到{}条数据", dataCount);

            // 4. 优化步骤数据（去重+排序，保证展示最新+完整的历史数据）
            optimizeStepData(trackDataList);

            // 5. 查询总条数
            Long total = trackDataMapper.countTrackData(query);
            total = total == null ? 0L : total;

            // 6. 构建并返回分页结果（直接构建，无需先 new 再 set）
            return new PageResult<>(trackDataList, total, pageNum, pageSize);
        } catch (Exception e) {
            log.error("分页查询追踪数据失败", e);
            throw new RuntimeException("查询追踪数据失败：" + e.getMessage());
        }
    }

    /**
     * 优化步骤数据：
     * 1. 去重：按页面名称去重，保留该页面所有历史数据
     * 2. 排序：按页面名称（忽略大小写）排序，若有访问时间则按时间倒序
     * 3. 空值处理：防止空指针，统一返回空列表而非 null
     *
     * @param trackList 追踪数据列表
     */
    private void optimizeStepData(List<TrackDataDTO> trackList) {
        if (CollectionUtils.isEmpty(trackList)) {
            return;
        }

        for (TrackDataDTO dto : trackList) {
            List<StepRawDTO> stepRawList = dto.getStepsRaw();
            // 空值处理：步骤原始数据为空，设置空列表
            if (CollectionUtils.isEmpty(stepRawList)) {
                dto.setSteps(Collections.emptyList());
                dto.setStepsRaw(Collections.emptyList());
                continue;
            }

            // 1. 按 pageName 分组，收集该页面的所有过滤后历史数据
            Map<String, List<Map<String, String>>> pageDataMap = new LinkedHashMap<>();
            for (StepRawDTO rawStep : stepRawList) {
                // 跳过空数据或空页面名称的步骤
                if (ObjectUtils.isEmpty(rawStep) || StringUtils.isEmpty(rawStep.getPageName())) {
                    continue;
                }

                // 过滤掉 key 以 "_" 开头的无效数据
                Map<String, String> filteredData = rawStep.getData().entrySet().stream()
                        .filter(entry -> !entry.getKey().startsWith("_"))
                        .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (k1, k2) -> k2));

                // 按 pageName 分组，保存所有历史数据
                pageDataMap.computeIfAbsent(rawStep.getPageName(), k -> new ArrayList<>())
                        .add(filteredData);
            }

            // 2. 构建优化后的 StepDTO 列表
            List<StepDTO> optimizedSteps = new ArrayList<>();
            for (Map.Entry<String, List<Map<String, String>>> entry : pageDataMap.entrySet()) {
                StepDTO stepDTO = new StepDTO();
                stepDTO.setPageName(entry.getKey());
                stepDTO.setData(entry.getValue());
                optimizedSteps.add(stepDTO);
            }

            // 3. 排序：按页面名称忽略大小写排序（可扩展：按访问时间排序）
            optimizedSteps.sort(Comparator.comparing(StepDTO::getPageName, String.CASE_INSENSITIVE_ORDER));

            // 4. 回写优化后的数据，清空原始数据
            dto.setSteps(optimizedSteps);
            dto.setStepsRaw(Collections.emptyList());
        }
    }

    /**
     * 清空所有追踪数据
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
     * 条件查询用户会话列表
     *
     * @param queryWrapper 查询条件
     * @return 用户会话列表
     */
    @Override
    public List<UserSession> list(LambdaQueryWrapper<UserSession> queryWrapper) {
        if (ObjectUtils.isEmpty(queryWrapper)) {
            log.warn("查询用户会话列表：查询条件为空，返回空列表");
            return Collections.emptyList();
        }

        try {
            return userSessionMapper.selectList(queryWrapper);
        } catch (Exception e) {
            log.error("查询用户会话列表失败", e);
            throw new RuntimeException("查询用户会话列表失败", e);
        }
    }

    @Override
    public long count(LambdaQueryWrapper<UserSession> objectLambdaQueryWrapper) {
        return userSessionMapper.selectCount(objectLambdaQueryWrapper);
    }

    /**
     * 批量删除数据
     *
     * @param sessionIds 会话ID列表
     */
    @Override
    public void deleteByIds(List<String> sessionIds) {
        // 1. 参数校验：会话ID列表为空，直接返回
        if (CollectionUtils.isEmpty(sessionIds)) {
            log.warn("批量删除追踪数据：会话ID列表为空，无需删除");
            return;
        }

        try {
            log.info("批量删除追踪数据：会话ID列表={}，共{}条", sessionIds, sessionIds.size());
            trackDataMapper.deleteUserSessionByIds(sessionIds);
            log.info("批量删除追踪数据成功：共删除{}条", sessionIds.size());
        } catch (Exception e) {
            log.error("批量删除追踪数据失败：会话ID列表={}", sessionIds, e);
            throw new RuntimeException("删除数据失败：" + e.getMessage());
        }
    }

    /**
     * 计算分页偏移量（公共方法，便于复用）
     *
     * @param pageNum  页码
     * @param pageSize 每页条数
     * @return 偏移量
     */
    private int calculatePageOffset(int pageNum, int pageSize) {
        // 防止 pageNum 小于1 或 pageSize 小于1，导致偏移量为负数
        if (pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize < 1) {
            pageSize = 10;
        }
        return (pageNum - 1) * pageSize;
    }
}