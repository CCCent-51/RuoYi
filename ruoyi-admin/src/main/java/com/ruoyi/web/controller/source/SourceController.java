package com.ruoyi.web.controller.source;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.request.ActivationRequest;
import com.ruoyi.system.domain.dto.UserAssetDTO;
import com.ruoyi.system.service.SourceMarketService;
import com.ruoyi.system.service.UserAssetService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/source")
@RequiredArgsConstructor
public class SourceController {

    private final UserAssetService userAssetService;
    private final SourceMarketService sourceMarketService;

    // 1. 获取已下载资产列表（包含关联域名和市场信息）
    @GetMapping("/installed-list")
    public R<?> getInstalledList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String query) {
        // 返回包含 DTO 的分页数据
        return R.ok(userAssetService.getInstalledAssets(page, size, query));
    }

    /**
     * 获取资产配置详情
     */
    @GetMapping("/config/{id}")
    public R<UserAssetDTO> getAssetConfig(@PathVariable Long id) {
        UserAssetDTO config = userAssetService.getAssetConfig(id);
        return R.ok(config);
    }

    // 2. 更新资产配置（包含更新关联的域名列表）
    @PutMapping("/update-config")
    public R<?> updateConfig(@RequestBody UserAssetDTO data) {
        // 入参改为 DTO，以便接收 domains 数组
        boolean success = userAssetService.updateAssetConfig(data);
        return success ? R.ok("更新成功") : R.fail(500, "更新失败");
    }

    // 3. 市场源码安装
    @PostMapping("/install/{id}")
    public R<?> install(@PathVariable Integer id, @RequestBody ActivationRequest activationRequest) {
        boolean success = userAssetService.installSource(id, activationRequest.getHardwareHash());
        return success ? R.ok("安装成功") : R.fail(500,"安装失败");
    }

    // 4. 删除资产（物理删除/逻辑删除及其关联表）
    @DeleteMapping("/delete/{id}")
    public R<?> delete(@PathVariable Long id) {
        boolean success = userAssetService.deleteAsset(id);
        return success ? R.ok("删除成功") : R.fail("删除失败");
    }

    // 5. 获取域名实时状态
    @GetMapping("/health/{id}")
    public R<?> getHealth(@PathVariable Long id) {
        return R.ok(userAssetService.getDomainHealth(id));
    }

    // 6. 市场源码列表查询
    @GetMapping("/market-list")
    public R<?> getMarketList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String title) {
        return R.ok(sourceMarketService.listPage(page, size, title));
    }
}