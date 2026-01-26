package com.ruoyi.web.controller.system;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.annotation.RequiresLicense;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.Result;
import com.ruoyi.system.domain.dto.AccessConfigAddDTO;
import com.ruoyi.system.domain.dto.AccessConfigBatchDeleteDTO;
import com.ruoyi.system.domain.dto.AccessConfigQueryDTO;
import com.ruoyi.system.domain.dto.AccessConfigStatusDTO;
import com.ruoyi.system.domain.vo.AccessConfigVO;
import com.ruoyi.system.service.AccessConfigurationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/domain")
public class AccessConfigurationController {

    @Autowired
    private AccessConfigurationService accessConfigurationService;

    @RequiresLicense
    @Log(title = "添加域名配置", businessType = BusinessType.INSERT)
    @RequestMapping("/addConfig")
    public Result<?> addConfig(@RequestBody AccessConfigAddDTO accessConfigAddDTO) {
        return accessConfigurationService.addConfig(accessConfigAddDTO);
    }

    /**
     * 分页查询域名配置列表
     * @param queryDTO 查询条件+分页参数
     * @return 分页结果
     */
    @RequiresLicense
    @GetMapping("/listConfig")
    public Result<IPage<AccessConfigVO>> listConfig(AccessConfigQueryDTO queryDTO) {
        IPage<AccessConfigVO> pageResult = accessConfigurationService.listConfig(queryDTO);
        return Result.ok(pageResult);
    }

    /**
     * 根据ID查询域名配置详情
     * @param id 配置ID
     * @return 配置详情（含子表数据）
     */
    @RequiresLicense
    @GetMapping("/getConfig/{id}")
    public Result<?> getConfig(@PathVariable Long id) {
        AccessConfigVO configVO = accessConfigurationService.getConfigById(id);
        if (configVO != null) {
            return Result.ok(configVO);
        } else {
            return Result.error("查询域名配置失败：配置不存在");
        }
    }

    /**
     * 编辑域名配置
     * @param addDTO 编辑DTO（复用新增DTO，含ID）
     * @return 操作结果
     */
    @RequiresLicense
    @Log(title = "编辑域名配置", businessType = BusinessType.UPDATE)
    @PostMapping("/editConfig")
    public Result<?> editConfig(@Validated @RequestBody AccessConfigAddDTO addDTO) {
        boolean success = accessConfigurationService.editConfig(addDTO);
        if (success) {
            return Result.ok("编辑域名配置成功");
        } else {
            return Result.error("编辑域名配置失败");
        }
    }

    /**
     * 单行删除域名配置
     * @param id 配置ID
     * @return 操作结果
     */
    @RequiresLicense
    @Log(title = "删除域名配置", businessType = BusinessType.DELETE)
    @PostMapping("/deleteConfig/{id}")
    public Result<?> deleteConfig(@PathVariable Long id) {
        boolean success = accessConfigurationService.deleteConfig(id);
        if (success) {
            return Result.ok("删除域名配置成功");
        } else {
            return Result.error("删除域名配置失败");
        }
    }

    /**
     * 批量删除域名配置
     * @param batchDeleteDTO 批量删除DTO（含ID列表）
     * @return 操作结果
     */
    @RequiresLicense
    @Log(title = "批量删除域名配置", businessType = BusinessType.DELETE)
    @PostMapping("/batchDeleteConfig")
    public Result<?> batchDeleteConfig(@Validated @RequestBody AccessConfigBatchDeleteDTO batchDeleteDTO) {
        boolean success = accessConfigurationService.batchDeleteConfig(batchDeleteDTO.getIds());
        if (success) {
            return Result.ok("批量删除域名配置成功");
        } else {
            return Result.error("批量删除域名配置失败");
        }
    }

    /**
     * 更新域名配置状态（启用/禁用）
     * @param statusDTO 状态更新DTO
     * @return 操作结果
     */
    @RequiresLicense
    @Log(title = "更新域名配置状态（启用/禁用）", businessType = BusinessType.UPDATE)
    @PostMapping("/updateStatus")
    public Result<?> updateStatus(@Validated @RequestBody AccessConfigStatusDTO statusDTO) {
        boolean success = accessConfigurationService.updateConfigStatus(statusDTO.getId(), statusDTO.getStatus());
        if (success) {
            String statusText = statusDTO.getStatus() == 1 ? "启用" : "禁用";
            return Result.ok("配置" + statusText + "成功");
        } else {
            String statusText = statusDTO.getStatus() == 1 ? "启用" : "禁用";
            return Result.error("配置" + statusText + "失败");
        }
    }
}
