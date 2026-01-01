package com.ruoyi.web.controller.endpoint;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.domain.PageResult;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.utils.Result;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.system.domain.AccessNumLog;
import com.ruoyi.system.domain.GetTrackerDataDto;
import com.ruoyi.system.domain.UserSession;
import com.ruoyi.system.domain.dto.TrackDataDTO;
import com.ruoyi.system.domain.dto.TrackQueryDTO;
import com.ruoyi.system.service.AccessNumLogService;
import com.ruoyi.system.service.ITrackDataService;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/track")
public class TrackDataController {

    // 注入对应的 service（保持你的原有注入方式）
    private final ITrackDataService trackDataService;
    private final AccessNumLogService accessNumLogService;

    // 构造方法注入（推荐，替代 @Autowired）
    public TrackDataController(ITrackDataService trackDataService, AccessNumLogService accessNumLogService) {
        this.trackDataService = trackDataService;
        this.accessNumLogService = accessNumLogService;
    }

    @GetMapping("/law")
    public Result<?> numLaw() {
        // 1. 定义今日时间范围（开始时间：今日00:00:00，结束时间：今日23:59:59）
        Date todayStart = DateUtil.beginOfDay(new Date());
        Date todayEnd = DateUtil.endOfDay(new Date());

        // 2. 优化查询：批量获取所需数据，避免全表查询
        // 2.1 查询今日访问日志
        List<String> todayIpList = accessNumLogService.list(
                new LambdaQueryWrapper<AccessNumLog>()
                        .ge(AccessNumLog::getLoginTime, todayStart)
                        .le(AccessNumLog::getLoginTime, todayEnd)
        ).stream().map(AccessNumLog::getIp).collect(Collectors.toList());
        int todayAccessNum = todayIpList.size(); // 今日访问量

        // 2.2 查询总访问量（使用count计数，不查全表）
        long allAccessNum = accessNumLogService.count(null);

        // 2.3 查询总用户会话数（count计数，不查全表）
        long totalUserSessionCount = trackDataService.count(null);
        // 2.4 查询总上鱼数（过滤userAgent非空，使用count计数）
        long allFishCount = trackDataService.count(
                new LambdaQueryWrapper<UserSession>()
                        .isNotNull(UserSession::getUserAgent)
        );

        // 2.5 查询今日上鱼数（先判断IP列表非空，再过滤时间+IP+userAgent）
        long todayFishCount = 0;
        if (!todayIpList.isEmpty()) {
            todayFishCount = trackDataService.count(
                    new LambdaQueryWrapper<UserSession>()
                            .ge(UserSession::getCreateTime, todayStart) // 假设UserSession有创建时间字段，匹配今日范围
                            .le(UserSession::getCreateTime, todayEnd)
                            .in(UserSession::getUserIp, todayIpList) // 正确：IP字段匹配IP列表
                            .isNotNull(UserSession::getUserAgent)
            );
        }

        // 3. 转化率计算：避免除零异常，保留2位小数
        // 3.1 总转化率
        String allConversion = "0.00";
        if (totalUserSessionCount > 0) {
            double allConversionRate = (double) allFishCount / totalUserSessionCount;
            allConversion = String.format("%.2f", allConversionRate); // 格式化保留2位小数
        }

        // 3.2 今日转化率
        String todayConversion = "0.00";
        if (todayAccessNum > 0 && todayFishCount > 0) {
            double todayConversionRate = (double) todayFishCount / todayAccessNum;
            todayConversion = String.format("%.2f", todayConversionRate); // 格式化保留2位小数
        }

        // 4. 构建返回DTO：避免双大括号初始化，使用常规set方法
        GetTrackerDataDto getTrackerDataDto = new GetTrackerDataDto();
        // 推荐：将DTO字段改为Long/Double类型，此处若需String可保持，建议优化DTO
        getTrackerDataDto.setAllAccessNum(allAccessNum);
        getTrackerDataDto.setTodayAccessNum(todayAccessNum);
        getTrackerDataDto.setAllFish(allFishCount);
        getTrackerDataDto.setTodayFish(todayFishCount);
        getTrackerDataDto.setAllConversion(allConversion);
        getTrackerDataDto.setTodayConversion(todayConversion);

        return Result.ok(getTrackerDataDto);
    }

    /**
     * 分页查询追踪数据
     */
    @PostMapping("/page")
    public R<PageResult<TrackDataDTO>> pageQuery(@RequestBody TrackQueryDTO query) {
        PageResult<TrackDataDTO> result = trackDataService.pageQuery(query);
        return R.ok(result);
    }

    /**
     * 批量删除数据（按sessionId）
     */
    @PostMapping("/delete")
    public R<Void> deleteData(@RequestBody List<String> sessionIds) {
        trackDataService.deleteByIds(sessionIds);
        return R.ok();
    }

    /**
     * 清空所有数据
     */
    @PostMapping("/clearAll")
    public R<Void> clearAll() {
        trackDataService.clearAll();
        return R.ok();
    }

    /**
     * 导出数据
     */
    @PostMapping("/export")
    public void exportData(@RequestBody TrackQueryDTO query, javax.servlet.http.HttpServletResponse response) {
        trackDataService.exportData(query, response);
    }

    @PostMapping("/bin")
    public R<TrackDataDTO> binData(@RequestBody TrackQueryDTO query) {
        return null;
    }
}
