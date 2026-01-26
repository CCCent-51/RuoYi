package com.ruoyi.web.controller.source;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.utils.EnvironmentFingerprintUtil;
import com.ruoyi.system.domain.DeployLog;
import com.ruoyi.system.domain.SourceMarket;
import com.ruoyi.system.domain.UserAsset;
import com.ruoyi.system.domain.dto.UserAssetDTO;
import com.ruoyi.system.mapper.UserAssetMapper;
import com.ruoyi.system.service.DeployLogService;
import com.ruoyi.system.service.DeployService;
import com.ruoyi.system.service.SourceMarketService;
import com.ruoyi.system.service.UserAssetService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/source")
@RequiredArgsConstructor
public class SourceController {

    private final UserAssetService userAssetService;
    private final SourceMarketService sourceMarketService;
    private final DeployService deployService;
    private final UserAssetMapper userAssetMapper;
    private final DeployLogService deployLogService;
    private final EnvironmentFingerprintUtil environmentFingerprintUtil;

    @GetMapping("/installed-list")
    public R<?> getInstalledList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String query,
            @RequestParam(required = false) Integer marketStatus,
            @RequestParam(required = false) Integer deployStatus) {
        return R.ok(userAssetService.getInstalledAssets(page, size, query, deployStatus, marketStatus));
    }

    @GetMapping("/config/{id}")
    public R<UserAssetDTO> getAssetConfig(@PathVariable Long id) {
        return R.ok(userAssetService.getAssetConfig(id));
    }

    @PutMapping("/update-config")
    public R<?> updateConfig(@RequestBody UserAssetDTO data) {
        boolean success = userAssetService.updateAssetConfig(data);
        return success ? R.ok("更新成功") : R.fail("更新失败");
    }

    @PostMapping("/install/{id}")
    public R<?> install(@PathVariable Integer id) {
        String environmentHash = environmentFingerprintUtil.generateEnvironmentHash();
        boolean success = userAssetService.installSource(id, environmentHash);
        return success ? R.ok("安装成功") : R.fail("安装失败");
    }

    @DeleteMapping("/delete/{id}")
    public R<?> delete(@PathVariable Long id) {
        boolean success = userAssetService.deleteAsset(id);
        return success ? R.ok("删除成功") : R.fail("删除失败");
    }

    @GetMapping("/health/{id}")
    public R<?> getHealth(@PathVariable Long id) {
        return R.ok(userAssetService.getDomainHealth(id));
    }

    // 部署相关接口
    @PostMapping("/deploy/{id}")
    public R<?> deploy(@PathVariable Long id) {
        boolean success = deployService.deploy(id);
        return success ? R.ok("部署已启动") : R.fail("部署启动失败");
    }

    @PostMapping("/update-source-all")
    public R<?> updateSourceAll() {
        boolean success = deployService.updateSourceAll();
        return success ? R.ok("源码更新成功") : R.fail("更新失败");
    }

    @PostMapping("/update-source/{id}")
    public R<?> updateSource(@PathVariable Long id) {
        boolean success = deployService.updateSource(id);
        return success ? R.ok("源码更新成功") : R.fail("更新失败");
    }

    @GetMapping("/deploy-status/{id}")
    public R<?> getDeployStatus(@PathVariable Long id) {
        return R.ok(deployService.getDeployStatus(id));
    }

    // 市场源码相关接口
    @GetMapping("/market-list")
    public R<?> getMarketList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String category) {
        return R.ok(sourceMarketService.listPage(page, size, query, category));
    }

    // 源码市场管理相关接口
    @PostMapping("/market")
    public R<?> createMarket(@RequestBody SourceMarket sourceMarket) {
        return R.ok(sourceMarketService.create(sourceMarket));
    }

    @PutMapping("/market/{id}")
    public R<?> updateMarket(@PathVariable Integer id, @RequestBody SourceMarket sourceMarket) {
        sourceMarket.setId(id);
        return R.ok(sourceMarketService.update(sourceMarket));
    }

    @DeleteMapping("/market/{id}")
    public R<?> deleteMarket(@PathVariable Integer id) {
        return R.ok(sourceMarketService.delete(id));
    }

    @GetMapping("/market/{id}")
    public R<?> getMarketDetail(@PathVariable Integer id) {
        return R.ok(sourceMarketService.getById(id));
    }

    @PostMapping("/market/batch-delete")
    public R<?> batchDeleteMarket(@RequestBody List<Integer> ids) {
        return R.ok(sourceMarketService.batchDelete(ids));
    }

    @PutMapping("/market/{id}/status")
    public R<?> toggleMarketStatus(@PathVariable Integer id) {
        boolean success = sourceMarketService.toggleStatus(id);
        return success ? R.ok("状态切换成功") : R.fail("状态切换失败");
    }

    @PutMapping("/auto-update/{id}")
    public R<?> setAutoUpdate(@PathVariable Long id, @RequestBody Map<String, Boolean> data) {
        Boolean autoUpdate = data.get("autoUpdate");
        if (autoUpdate == null) {
            return R.fail("参数错误");
        }

        UserAsset asset = userAssetMapper.selectAssetsById(id);
        if (asset == null) {
            return R.fail("资产不存在");
        }

        asset.setAutoUpdate(autoUpdate ? 1 : 0);
        userAssetMapper.updateById(asset);
        return R.ok("设置成功");
    }

    @PostMapping("/deploy-log")
    public R<?> getDeployLog(@RequestBody DeployLog deployLog) {
        return R.ok(deployLogService.getDeployLogList(deployLog.getAssetId()));
    }
}