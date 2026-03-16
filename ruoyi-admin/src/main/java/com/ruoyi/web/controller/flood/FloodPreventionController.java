package com.ruoyi.web.controller.flood;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.flood.annotation.FloodLimit;
import com.ruoyi.common.flood.enums.BlockType;
import com.ruoyi.common.flood.enums.LimitStrategy;
import com.ruoyi.common.flood.model.BlackListEntry;
import com.ruoyi.common.flood.service.BlackListService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

/**
 * 防洪防御管理控制器
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/flood")
public class FloodPreventionController extends BaseController {

    @Autowired
    private BlackListService blackListService;

    /**
     * 获取黑名单列表
     */
    @PreAuthorize("@ss.hasPermi('flood:blacklist:list')")
    @GetMapping("/blacklist")
    public TableDataInfo list(@RequestParam(required = false) BlockType type) {
        // 简化实现，实际应该分页查询
        return getDataTable(List.of());
    }

    /**
     * 添加 IP 到黑名单
     */
    @PreAuthorize("@ss.hasPermi('flood:blacklist:add')")
    @Log(title = "防洪管理", businessType = BusinessType.INSERT)
    @PostMapping("/blacklist/ip")
    public AjaxResult addIpBlacklist(@RequestBody BlacklistRequest request) {
        blackListService.addToBlackList(
                request.getTarget(),
                BlockType.IP,
                request.getReason(),
                request.getDuration()
        );
        return AjaxResult.success();
    }

    /**
     * 从黑名单移除
     */
    @PreAuthorize("@ss.hasPermi('flood:blacklist:remove')")
    @Log(title = "防洪管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/blacklist/{type}/{target}")
    public AjaxResult remove(@PathVariable BlockType type, @PathVariable String target) {
        blackListService.removeFromBlackList(target, type);
        return AjaxResult.success();
    }

    /**
     * 批量添加黑名单
     */
    @PreAuthorize("@ss.hasPermi('flood:blacklist:add')")
    @Log(title = "防洪管理", businessType = BusinessType.INSERT)
    @PostMapping("/blacklist/batch")
    public AjaxResult batchAdd(@RequestBody BatchBlacklistRequest request) {
        blackListService.batchAddToBlackList(
                request.getTargets(),
                request.getType(),
                request.getReason(),
                request.getDuration()
        );
        return AjaxResult.success();
    }

    /**
     * 获取防洪统计
     */
    @PreAuthorize("@ss.hasPermi('flood:stats:query')")
    @GetMapping("/stats")
    public AjaxResult stats() {
        // 简化实现
        return AjaxResult.success(new StatsResponse());
    }

    /**
     * 限流测试接口 - 滑动窗口
     */
    @FloodLimit(
            key = "test:sliding",
            strategy = LimitStrategy.SLIDING_WINDOW,
            timeWindow = 60,
            maxCount = 10,
            message = "测试接口限流：请求过于频繁"
    )
    @GetMapping("/test/sliding")
    public AjaxResult testSlidingWindow() {
        return AjaxResult.success("滑动窗口限流测试通过");
    }

    /**
     * 限流测试接口 - 令牌桶
     */
    @FloodLimit(
            key = "test:token",
            strategy = LimitStrategy.TOKEN_BUCKET,
            bucketCapacity = 10,
            tokenRate = 2,
            message = "测试接口限流：令牌不足"
    )
    @GetMapping("/test/token")
    public AjaxResult testTokenBucket() {
        return AjaxResult.success("令牌桶限流测试通过");
    }

    /**
     * 限流测试接口 - 自动封禁
     */
    @FloodLimit(
            key = "test:auto-block",
            strategy = LimitStrategy.SLIDING_WINDOW,
            timeWindow = 60,
            maxCount = 5,
            autoBlock = true,
            blockThreshold = 3,
            blockDuration = 300,
            message = "测试接口限流：触发自动封禁"
    )
    @GetMapping("/test/auto-block")
    public AjaxResult testAutoBlock() {
        return AjaxResult.success("自动封禁测试通过");
    }

    // ==================== 请求/响应类 ====================

    public static class BlacklistRequest {
        private String target;
        private String reason;
        private Long duration;

        public String getTarget() { return target; }
        public void setTarget(String target) { this.target = target; }
        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
        public Long getDuration() { return duration; }
        public void setDuration(Long duration) { this.duration = duration; }
    }

    public static class BatchBlacklistRequest {
        private Set<String> targets;
        private BlockType type;
        private String reason;
        private Long duration;

        public Set<String> getTargets() { return targets; }
        public void setTargets(Set<String> targets) { this.targets = targets; }
        public BlockType getType() { return type; }
        public void setType(BlockType type) { this.type = type; }
        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
        public Long getDuration() { return duration; }
        public void setDuration(Long duration) { this.duration = duration; }
    }

    public static class StatsResponse {
        private long totalRequests = 100000;
        private long limitedRequests = 500;
        private long blockedIPs = 50;
        private double currentQPS = 150.5;

        public long getTotalRequests() { return totalRequests; }
        public void setTotalRequests(long totalRequests) { this.totalRequests = totalRequests; }
        public long getLimitedRequests() { return limitedRequests; }
        public void setLimitedRequests(long limitedRequests) { this.limitedRequests = limitedRequests; }
        public long getBlockedIPs() { return blockedIPs; }
        public void setBlockedIPs(long blockedIPs) { this.blockedIPs = blockedIPs; }
        public double getCurrentQPS() { return currentQPS; }
        public void setCurrentQPS(double currentQPS) { this.currentQPS = currentQPS; }
    }
}
