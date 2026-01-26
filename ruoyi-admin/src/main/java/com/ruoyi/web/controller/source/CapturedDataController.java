package com.ruoyi.web.controller.source;

import com.ruoyi.common.annotation.RequiresLicense;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.system.service.CapturedDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/captured")
@RequiredArgsConstructor
public class CapturedDataController extends BaseController {

    private final CapturedDataService capturedDataService;

    // 1. 分页查询捕获数据列表
    @RequiresLicense
    @GetMapping("/list")
    public R<?> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer assetId,
            @RequestParam(required = false) String account) {
        return R.ok(capturedDataService.selectPageList(page, size, assetId, account));
    }

    // 2. 获取单条详细内容（含 JSON 解析）
    @RequiresLicense
    @GetMapping("/{id}")
    public R<?> getInfo(@PathVariable Integer id) {
        return R.ok(capturedDataService.selectById(id));
    }

    // 3. 标记为已读
    @RequiresLicense
    @PutMapping("/read/{id}")
    public R<?> markAsRead(@PathVariable Integer id) {
        return capturedDataService.updateReadStatus(id) ? R.ok() : R.fail("更新失败");
    }

    // 4. 批量删除
    @RequiresLicense
    @DeleteMapping("/delete")
    public R<?> remove(@RequestBody Integer[] ids) {
        return capturedDataService.deleteBatch(ids) ? R.ok() : R.fail("删除失败");
    }
}