package com.ruoyi.system.service.impl;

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
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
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

    private RestTemplate restTemplate = new RestTemplate();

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

    @Override
    public void exportData(TrackQueryDTO query, HttpServletResponse response) {
        try {
            // 1. 重置响应头（避免响应乱码/格式错误）
            response.reset();
            // 2. 查询待导出的原始数据
            List<TrackDataDTO> trackDataList = trackDataMapper.queryTrackData(query);
            // 3. 处理空数据（避免空指针）
            List<TrackDataExcelVO> exportList = new ArrayList<>();
            if (!CollectionUtils.isEmpty(trackDataList)) {
                // 将DTO转换为Excel专用VO（处理复杂字段）
                exportList = trackDataList.stream()
                        .map(TrackDataExcelVO::fromDTO)
                        .filter(java.util.Objects::nonNull) // 过滤null值
                        .collect(Collectors.toList());
            }

            // 4. 设置Excel响应头（关键：指定文件格式、编码、下载文件名）
            String fileName = "轨迹数据导出_" + System.currentTimeMillis() + ".xlsx";
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("UTF-8");
            // URLEncoder.encode避免中文文件名乱码
            String encodedFileName = URLEncoder.encode(fileName, "UTF-8");
            response.setHeader("Content-Disposition", "attachment; filename=\"" + encodedFileName + "\"");
            // 暴露响应头（便于前端获取文件名）
            response.setHeader("Access-Control-Expose-Headers", "Content-Disposition");

            // 5. 构建Excel样式（可选：设置表头居中、内容居左，提升可读性）
            WriteCellStyle headWriteCellStyle = new WriteCellStyle();
            headWriteCellStyle.setHorizontalAlignment(HorizontalAlignment.CENTER); // 表头居中
            WriteCellStyle contentWriteCellStyle = new WriteCellStyle();
            contentWriteCellStyle.setHorizontalAlignment(HorizontalAlignment.LEFT); // 内容居左
            HorizontalCellStyleStrategy styleStrategy = new HorizontalCellStyleStrategy(headWriteCellStyle, contentWriteCellStyle);

            // 6. EasyExcel写入响应流（核心导出逻辑）
            EasyExcel.write(response.getOutputStream(), TrackDataExcelVO.class)
                    .sheet("轨迹数据") // Excel工作表名称
                    .registerWriteHandler(styleStrategy) // 注册样式
                    .doWrite(exportList); // 写入数据

        } catch (IOException e) {
            // 异常处理：打印日志+设置错误响应
            log.error("轨迹数据导出失败", e);
            response.setContentType("text/plain;charset=UTF-8");
            try {
                response.getWriter().write("导出失败：" + e.getMessage());
            } catch (IOException ex) {
                log.error("响应导出失败信息异常", ex);
            }
        }
    }

    @Value("${bin-check.rapidapi.key}")
    private String rapidApiKey;

    @Value("${bin-check.rapidapi.host}")
    private String rapidApiHost;

    @Value("${bin-check.rapidapi.url}")
    private String binCheckUrl;

    /**
     * 银行卡BIN查询核心方法（RestTemplate 实现）
     * @param bin 银行卡BIN号码（6位）
     * @return R<BinCheckResponseDTO> 统一返回格式
     */
    @Override
    public R<BinCheckResponseDTO> binData(String bin) {
        // 1. 入参校验
        if (!StringUtils.hasText(bin)) {
            log.error("BIN查询失败：入参为空或BIN号码缺失");
            return R.fail("BIN号码不能为空");
        }
        String binNumber = bin.trim();

        // 2. 构建请求URL
        String requestUrl = binCheckUrl + "?bin=" + binNumber;
        log.info("开始调用BIN查询API，URL：{}", requestUrl);

        // 3. 构建请求头（设置 RapidAPI 所需的头信息）
        HttpHeaders headers = new HttpHeaders();
        headers.set("x-rapidapi-key", rapidApiKey);
        headers.set("x-rapidapi-host", rapidApiHost);
        // 设置请求体类型（GET请求可省略，此处为规范添加）
        headers.setContentType(MediaType.APPLICATION_JSON);

        // 4. 封装 HttpEntity（请求头 + 请求体，GET请求体为null）
        HttpEntity<Void> httpEntity = new HttpEntity<>(headers);

        try {
            // 5. RestTemplate 同步发送 GET 请求
            ResponseEntity<String> responseEntity = restTemplate.exchange(
                    requestUrl,          // 请求URL
                    HttpMethod.GET,       // 请求方式
                    httpEntity,           // 请求头/请求体
                    String.class          // 响应体类型（先获取字符串，再解析为DTO）
            );

            // 6. 校验响应状态码
            if (!responseEntity.getStatusCode().is2xxSuccessful()) {
                log.error("BIN查询API响应失败，状态码：{}，BIN：{}", responseEntity.getStatusCode(), binNumber);
                return R.fail("API响应失败，状态码：" + responseEntity.getStatusCode());
            }

            // 7. 获取响应体字符串
            String responseJson = responseEntity.getBody();
            if (!StringUtils.hasText(responseJson)) {
                log.error("BIN查询API返回空响应，BIN：{}", binNumber);
                return R.fail("API返回数据为空");
            }

            // 8. JSON字符串转换为 BinCheckResponseDTO
            BinCheckResponseDTO binResponse = JSON.parseObject(responseJson, BinCheckResponseDTO.class);
            log.info("BIN查询成功，BIN：{}，响应结果：{}", binNumber, JSON.toJSONString(binResponse));

            // 9. 封装并返回成功结果
            return R.ok(binResponse, "BIN信息查询成功");

        } catch (Exception e) {
            log.error("BIN查询异常，BIN：{}", binNumber, e);
            // 捕获所有异常，返回失败结果
            return R.fail("查询异常：" + e.getMessage());
        }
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