package com.ruoyi.web.controller.endpoint;

import cn.hutool.core.date.LocalDateTimeUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.RequiresLicense;
import com.ruoyi.common.core.domain.PageResult;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.domain.AccessNumLog;
import com.ruoyi.system.domain.GetTrackerDataDto;
import com.ruoyi.system.domain.UserSession;
import com.ruoyi.system.domain.dto.BinCheckResponseDTO;
import com.ruoyi.system.domain.dto.TrackDataDTO;
import com.ruoyi.system.domain.dto.TrackQueryDTO;
import com.ruoyi.system.domain.dto.TrendDataDto;
import com.ruoyi.system.service.AccessNumLogService;
import com.ruoyi.system.service.ITrackDataService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 追踪数据控制器（优化版）
 * 功能：访问统计、分页查询、删除、导出、BIN查询
 */
@Slf4j
@RestController
@RequestMapping("/api/track")
@RequiredArgsConstructor // 替代@Autowired，构造器注入，提高可测试性
public class TrackDataController {

    // 提取常量，消除魔法值
    private static final String CONVERSION_FORMAT = "%.2f";
    private static final String DEFAULT_CONVERSION = "0.00";

    private final ITrackDataService trackDataService;
    private final AccessNumLogService accessNumLogService;

    @GetMapping("/trend")
    @RequiresLicense
    public R<List<TrendDataDto>> getTrendData() {
        List<TrendDataDto> list = trackDataService.getWeeklyTrend();

        return R.ok(list);
    }

    @GetMapping("/law")
    @RequiresLicense
    public R<GetTrackerDataDto> numLaw() {
        try {
            // 优化：使用LocalDateTime替代Date，线程安全且API更友好
            LocalDateTime todayStart = LocalDateTimeUtil.beginOfDay(LocalDateTime.now());
            LocalDateTime todayEnd = LocalDateTimeUtil.endOfDay(LocalDateTime.now());

            // 2.1 查询今日访问日志（优化：直接查询IP列表，避免流式处理冗余）
            List<String> todayIpList = accessNumLogService.list(
                            new LambdaQueryWrapper<AccessNumLog>()
                                    .ge(AccessNumLog::getLoginTime, todayStart)
                                    .le(AccessNumLog::getLoginTime, todayEnd)
                    ).stream()
                    .map(AccessNumLog::getIp)
                    .filter(StringUtils::hasText) // 过滤空IP
                    .collect(Collectors.toList());
            int todayAccessNum = todayIpList.size();

            // 2.2 查询总访问量、总用户会话数、总上鱼数（count计数，性能最优）
            long allAccessNum = accessNumLogService.count();
            long totalUserSessionCount = trackDataService.count(null);
            long allFishCount = trackDataService.count(
                    new LambdaQueryWrapper<UserSession>()
                            .isNotNull(UserSession::getUserAgent)
            );

            // 2.5 查询今日上鱼数（优化：空列表直接返回0，避免无效查询）
            long todayFishCount = 0;
            if (!todayIpList.isEmpty()) {
                todayFishCount = trackDataService.count(
                        new LambdaQueryWrapper<UserSession>()
                                .ge(UserSession::getCreateTime, todayStart)
                                .le(UserSession::getCreateTime, todayEnd)
                                .in(UserSession::getUserIp, todayIpList)
                                .isNotNull(UserSession::getUserAgent)
                );
            }

            // 3. 转化率计算（优化：提取逻辑，避免重复代码，防止除零异常）
            String allConversion = calculateConversion(allFishCount, totalUserSessionCount);
            String todayConversion = calculateConversion(todayFishCount, todayAccessNum);

            // 4. 构建返回DTO（优化：使用建造者模式/链式调用，更优雅）
            GetTrackerDataDto trackerDataDto = new GetTrackerDataDto();
            trackerDataDto.setAllAccessNum(allAccessNum);
            trackerDataDto.setTodayAccessNum(todayAccessNum);
            trackerDataDto.setAllFish(allFishCount);
            trackerDataDto.setTodayFish(todayFishCount);
            trackerDataDto.setAllConversion(allConversion);
            trackerDataDto.setTodayConversion(todayConversion);

            return R.ok(trackerDataDto);
        } catch (Exception e) {
            log.error("查询访问统计数据失败", e);
            return R.fail("查询访问统计失败：" + e.getMessage());
        }
    }

    /**
     * 分页查询追踪数据
     * 优化：补充参数校验，统一异常处理
     */
    @PostMapping("/page")
    @RequiresLicense
    public R<PageResult<TrackDataDTO>> pageQuery(@RequestBody(required = false) TrackQueryDTO query) {
        try {
            // 参数校验：query为空则初始化默认值
            if (query == null) {
                query = new TrackQueryDTO();
                query.setPageNum(1);
                query.setPageSize(10);
            }
            PageResult<TrackDataDTO> result = trackDataService.pageQuery(query);
            return R.ok(result);
        } catch (Exception e) {
            log.error("分页查询追踪数据失败", e);
            return R.fail("分页查询失败：" + e.getMessage());
        }
    }

    /**
     * 批量删除数据（按sessionId）
     * 优化：校验sessionIds非空
     */
    @PostMapping("/delete")
    @RequiresLicense
    public R<Void> deleteData(@RequestBody List<String> sessionIds) {
        try {
            if (sessionIds == null || sessionIds.isEmpty()) {
                return R.fail("待删除的会话ID列表不能为空");
            }
            trackDataService.deleteByIds(sessionIds);
            return R.ok();
        } catch (Exception e) {
            log.error("批量删除追踪数据失败", e);
            return R.fail("批量删除失败：" + e.getMessage());
        }
    }

    /**
     * 清空所有数据
     * 优化：增加日志记录，统一异常处理
     */
    @PostMapping("/clearAll")
    @RequiresLicense
    public R<Void> clearAll() {
        try {
            log.info("开始执行清空所有追踪数据操作");
            trackDataService.clearAll();
            log.info("清空所有追踪数据操作执行成功");
            return R.ok();
        } catch (Exception e) {
            log.error("清空所有追踪数据失败", e);
            return R.fail("清空数据失败：" + e.getMessage());
        }
    }

    /**
     * 导出数据
     * 优化：参数校验，避免空指针
     */
    @PostMapping("/export")
    @RequiresLicense
    public void exportData(@RequestBody(required = false) TrackQueryDTO query, HttpServletResponse response) {
        try {
            // 参数校验：query为空则初始化
            if (query == null) {
                query = new TrackQueryDTO();
            }
            trackDataService.exportData(query, response);
        } catch (Exception e) {
            log.error("导出追踪数据失败", e);
            response.setContentType("text/plain;charset=UTF-8");
            try {
                response.getWriter().write("导出失败：" + e.getMessage());
            } catch (Exception ex) {
                log.error("响应导出失败信息异常", ex);
            }
        }
    }

    /**
     * BIN查询
     * 优化：校验bin非空，统一异常处理
     */
    @PostMapping("/bin/{bin}")
    @RequiresLicense
    public R<BinCheckResponseDTO> binData(@PathVariable(value = "bin") String bin) {
        try {
            if (!StringUtils.hasText(bin)) {
                return R.fail("BIN号码不能为空");
            }
            return trackDataService.binData(bin.trim());
        } catch (Exception e) {
            log.error("BIN查询失败，BIN：{}", bin, e);
            return R.fail("BIN查询失败：" + e.getMessage());
        }
    }

    /**
     * 转化率计算公共方法
     * 提取重复逻辑，提高可维护性
     * @param numerator 分子（上鱼数）
     * @param denominator 分母（访问数/会话数）
     * @return 格式化后的转化率
     */
    private String calculateConversion(long numerator, long denominator) {
        if (denominator <= 0 || numerator <= 0) {
            return DEFAULT_CONVERSION;
        }
        double conversionRate = (double) numerator / denominator;
        return String.format(CONVERSION_FORMAT, conversionRate);
    }
}