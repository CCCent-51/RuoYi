package com.ruoyi.system.service.impl;

import cn.hutool.core.date.LocalDateTimeUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.write.metadata.style.WriteCellStyle;
import com.alibaba.excel.write.style.HorizontalCellStyleStrategy;
import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.domain.PageResult;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.domain.UserSession;
import com.ruoyi.system.domain.dto.*;
import com.ruoyi.system.domain.vo.TrackDataExcelVO;
import com.ruoyi.system.mapper.TrackDataMapper;
import com.ruoyi.system.mapper.UserSessionMapper;
import com.ruoyi.system.service.ITrackDataService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.Comparator;
import java.util.stream.Collectors;

/**
 * 追踪数据服务实现类（优化版）
 * 核心功能：分页查询、删除、清空数据、导出、BIN查询
 * 优化点：性能提升、稳定性增强、代码更规范、可维护性更高
 */
@Slf4j
@Service
public class TrackDataServiceImpl implements ITrackDataService {

    @Autowired
    private TrackDataMapper trackDataMapper;
    @Autowired
    private UserSessionMapper userSessionMapper;

    private RestTemplate restTemplate = new RestTemplate();

    // 配置项注入
    @Value("${bin-check.rapidapi.key}")
    private String rapidApiKey;

    @Value("${bin-check.rapidapi.host}")
    private String rapidApiHost;

    @Value("${bin-check.rapidapi.url}")
    private String binCheckUrl;

    /**
     * 分页查询追踪数据
     * 优化：参数默认值处理、异常细化、日志增强
     */
    @Override
    public PageResult<TrackDataDTO> pageQuery(TrackQueryDTO query) {
        // 1. 参数校验与默认值初始化
        if (Objects.isNull(query)) {
            log.warn("分页查询追踪数据：查询条件为空，返回空结果");
            return new PageResult<>(Collections.emptyList(), 0L, 1, 10);
        }

        try {
            // 2. 分页参数处理（提取公共方法，消除冗余）
            int pageNum = Optional.ofNullable(query.getPageNum()).filter(num -> num >= 1).orElse(1);
            int pageSize = Optional.ofNullable(query.getPageSize()).filter(size -> size >= 1).orElse(10);
            int offset = calculatePageOffset(pageNum, pageSize);
            query.setOffset(offset);

            // 3. 查询分页数据
            List<TrackDataDTO> trackDataList = trackDataMapper.queryTrackData(query);
            int dataCount = CollectionUtils.isEmpty(trackDataList) ? 0 : trackDataList.size();
            log.info("分页查询追踪数据：页码{}，每页{}条，查询到{}条数据", pageNum, pageSize, dataCount);

            // 4. 优化步骤数据（去重+排序）
            optimizeStepData(trackDataList);

            // 5. 查询总条数
            Long total = Optional.ofNullable(trackDataMapper.countTrackData(query)).orElse(0L);

            // 6. 构建分页结果
            return new PageResult<>(trackDataList, total, pageNum, pageSize);
        } catch (Exception e) {
            log.error("分页查询追踪数据失败，查询条件：{}", JSON.toJSONString(query), e);
            throw new RuntimeException("查询追踪数据失败：" + e.getMessage());
        }
    }

    /**
     * 优化步骤数据：去重、排序、空值处理
     */
    private void optimizeStepData(List<TrackDataDTO> trackList) {
        if (CollectionUtils.isEmpty(trackList)) {
            return;
        }

        trackList.forEach(dto -> {
            List<StepRawDTO> stepRawList = Optional.ofNullable(dto.getStepsRaw()).orElse(Collections.emptyList());
            // 空值处理
            if (stepRawList.isEmpty()) {
                dto.setSteps(Collections.emptyList());
                dto.setStepsRaw(Collections.emptyList());
                return;
            }

            // 1. 按pageName分组，过滤无效数据（优化：使用LinkedHashMap保证顺序）
            Map<String, List<Map<String, String>>> pageDataMap = stepRawList.stream()
                    .filter(Objects::nonNull)
                    .filter(raw -> StringUtils.hasText(raw.getPageName()))
                    .collect(Collectors.groupingBy(
                            StepRawDTO::getPageName,
                            LinkedHashMap::new, // 保留插入顺序
                            Collectors.mapping(this::filterInvalidData, Collectors.toList())
                    ));

            // 2. 构建优化后的StepDTO列表
            List<StepDTO> optimizedSteps = pageDataMap.entrySet().stream()
                    .map(entry -> {
                        StepDTO stepDTO = new StepDTO();
                        stepDTO.setPageName(entry.getKey());
                        stepDTO.setData(entry.getValue());
                        return stepDTO;
                    })
                    .collect(Collectors.toList());

            // 3. 排序：按页面名称忽略大小写排序
            optimizedSteps.sort(Comparator.comparing(StepDTO::getPageName, String.CASE_INSENSITIVE_ORDER));

            // 4. 回写数据
            dto.setSteps(optimizedSteps);
            dto.setStepsRaw(Collections.emptyList());
        });
    }

    /**
     * 过滤无效数据（key以_开头的字段）
     */
    private Map<String, String> filterInvalidData(StepRawDTO rawStep) {
        return Optional.ofNullable(rawStep.getData()).orElse(Collections.emptyMap()).entrySet().stream()
                .filter(entry -> !entry.getKey().startsWith("_"))
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (k1, k2) -> k2, // 重复key取后者
                        LinkedHashMap::new
                ));
    }

    /**
     * 清空所有追踪数据
     * 优化：日志增强，异常细化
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
     */
    @Override
    public List<UserSession> list(LambdaQueryWrapper<UserSession> queryWrapper) {
        if (Objects.isNull(queryWrapper)) {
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
    public long count(LambdaQueryWrapper<UserSession> queryWrapper) {
        try {
            return userSessionMapper.selectCount(Optional.ofNullable(queryWrapper).orElseGet(LambdaQueryWrapper::new));
        } catch (Exception e) {
            log.error("统计用户会话数量失败", e);
            throw new RuntimeException("统计用户会话数量失败", e);
        }
    }

    /**
     * 导出数据
     * 优化：样式优化、空数据处理、响应头规范
     */
    @Override
    public void exportData(TrackQueryDTO query, HttpServletResponse response) {
        try {
            // 1. 重置响应
            response.reset();

            // 2. 查询数据
            List<TrackDataDTO> trackDataList = trackDataMapper.queryTrackData(query);
            List<TrackDataExcelVO> exportList = CollectionUtils.isEmpty(trackDataList) ?
                    Collections.emptyList() :
                    trackDataList.stream()
                            .map(TrackDataExcelVO::fromDTO)
                            .filter(Objects::nonNull)
                            .collect(Collectors.toList());

            // 3. 设置响应头
            String fileName = "轨迹数据导出_" + System.currentTimeMillis() + ".xlsx";
            String encodedFileName = URLEncoder.encode(fileName, "UTF-8");
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("UTF-8");
            response.setHeader("Content-Disposition", "attachment; filename=\"" + encodedFileName + "\"");
            response.setHeader("Access-Control-Expose-Headers", "Content-Disposition");

            // 4. 构建Excel样式
            HorizontalCellStyleStrategy styleStrategy = buildExcelCellStyleStrategy();

            // 5. 写入数据
            EasyExcel.write(response.getOutputStream(), TrackDataExcelVO.class)
                    .sheet("轨迹数据")
                    .registerWriteHandler(styleStrategy)
                    .doWrite(exportList);

        } catch (IOException e) {
            log.error("轨迹数据导出失败", e);
            response.setContentType("text/plain;charset=UTF-8");
            try {
                response.getWriter().write("导出失败：" + e.getMessage());
            } catch (IOException ex) {
                log.error("响应导出失败信息异常", ex);
            }
        }
    }

    /**
     * 构建Excel单元格样式策略
     * 提取公共方法，提高可复用性
     */
    private HorizontalCellStyleStrategy buildExcelCellStyleStrategy() {
        WriteCellStyle headWriteCellStyle = new WriteCellStyle();
        headWriteCellStyle.setHorizontalAlignment(HorizontalAlignment.CENTER); // 表头居中

        WriteCellStyle contentWriteCellStyle = new WriteCellStyle();
        contentWriteCellStyle.setHorizontalAlignment(HorizontalAlignment.LEFT); // 内容居左

        return new HorizontalCellStyleStrategy(headWriteCellStyle, contentWriteCellStyle);
    }

    /**
     * 银行卡BIN查询
     * 优化：使用UriComponentsBuilder构建URL，避免拼接错误；增强异常处理
     */
    @Override
    public R<BinCheckResponseDTO> binData(String bin) {
        // 1. 入参校验
        if (!StringUtils.hasText(bin)) {
            log.error("BIN查询失败：入参为空");
            return R.fail("BIN号码不能为空");
        }
        String binNumber = bin.trim();

        try {
            // 2. 构建请求URL（优化：使用UriComponentsBuilder，避免URL拼接错误）
            String requestUrl = UriComponentsBuilder.fromHttpUrl(binCheckUrl)
                    .queryParam("bin", binNumber)
                    .toUriString();
            log.info("开始调用BIN查询API，URL：{}", requestUrl);

            // 3. 构建请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("x-rapidapi-key", rapidApiKey);
            headers.set("x-rapidapi-host", rapidApiHost);

            HttpEntity<Void> httpEntity = new HttpEntity<>(headers);

            // 4. 发送请求
            ResponseEntity<String> responseEntity = restTemplate.exchange(
                    requestUrl,
                    HttpMethod.GET,
                    httpEntity,
                    String.class
            );

            // 5. 响应校验
            if (!responseEntity.getStatusCode().is2xxSuccessful()) {
                log.error("BIN查询API响应失败，状态码：{}，BIN：{}", responseEntity.getStatusCode(), binNumber);
                return R.fail("API响应失败，状态码：" + responseEntity.getStatusCode());
            }

            String responseJson = responseEntity.getBody();
            if (!StringUtils.hasText(responseJson)) {
                log.error("BIN查询API返回空响应，BIN：{}", binNumber);
                return R.fail("API返回数据为空");
            }

            // 6. 转换数据
            BinCheckResponseDTO binResponse = JSON.parseObject(responseJson, BinCheckResponseDTO.class);
            log.info("BIN查询成功，BIN：{}，响应结果：{}", binNumber, JSON.toJSONString(binResponse));

            return R.ok(binResponse, "BIN信息查询成功");

        } catch (Exception e) {
            log.error("BIN查询异常，BIN：{}", binNumber, e);
            return R.fail("查询异常：" + e.getMessage());
        }
    }

    @Override
    public List<TrendDataDto> getWeeklyTrend() {
        // 1. 定义时间范围：最近 7 天
        LocalDateTime startTime = LocalDateTimeUtil.beginOfDay(LocalDateTime.now().minusDays(6));

        // 2. 获取原始数据
        List<Map<String, Object>> accessRaw = trackDataMapper.getAccessTrend(startTime);
        List<Map<String, Object>> fishRaw = trackDataMapper.getFishTrend(startTime);

        // 3. 转为 Map 结构方便 O(1) 查找
        Map<String, Long> accessMap = accessRaw.stream().collect(Collectors.toMap(
                m -> m.get("day").toString(),
                m -> Long.valueOf(m.get("count").toString()),
                (v1, v2) -> v1
        ));

        Map<String, Long> fishMap = fishRaw.stream().collect(Collectors.toMap(
                m -> m.get("day").toString(),
                m -> Long.valueOf(m.get("count").toString()),
                (v1, v2) -> v1
        ));

        // 4. 循环补全 7 天数据
        List<TrendDataDto> fullTrend = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");

        for (int i = 6; i >= 0; i--) {
            String targetDay = now.minusDays(i).format(formatter);

            TrendDataDto dto = new TrendDataDto();
            dto.setDay(targetDay);
            // 补零逻辑：Map 中不存在则设为 0
            dto.setAccessCount(accessMap.getOrDefault(targetDay, 0L));
            dto.setFishCount(fishMap.getOrDefault(targetDay, 0L));

            fullTrend.add(dto);
        }

        return fullTrend;
    }

    /**
     * 批量删除数据
     * 优化：空值校验，日志增强
     */
    @Override
    public void deleteByIds(List<String> sessionIds) {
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
     * 计算分页偏移量
     * 公共方法，参数校验，避免负数偏移量
     */
    private int calculatePageOffset(int pageNum, int pageSize) {
        int validPageNum = Math.max(pageNum, 1);
        int validPageSize = Math.max(pageSize, 1);
        return (validPageNum - 1) * validPageSize;
    }
}