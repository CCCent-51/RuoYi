package com.ruoyi.web.controller.adconfig;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.system.domain.AdLevel;
import com.ruoyi.system.service.IAdLevelService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

/**
 * 广告层级 信息操作处理
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
@Api(tags = "广告层级管理")
@RestController
@RequestMapping("/adconfig/level")
public class AdLevelController extends BaseController
{
    @Autowired
    private IAdLevelService adLevelService;

    /**
     * 查询广告层级列表（根据配置ID）
     */
    @ApiOperation("查询广告层级列表")
    @GetMapping("/list/{configId}")
    public AjaxResult listByConfigId(@PathVariable("configId") Long configId)
    {
        List<AdLevel> list = adLevelService.selectAdLevelListByConfigId(configId);
        return success(list);
    }

    /**
     * 获取广告层级详细信息
     */
    @ApiOperation("查询广告层级详细")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(adLevelService.selectAdLevelById(id));
    }

    /**
     * 新增广告层级
     */
    @ApiOperation("新增广告层级")
    @Log(title = "广告层级", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody AdLevel adLevel)
    {
        // 验证层级唯一性（同一配置下层级不能重复）
        if (adLevelService.checkLevelExists(adLevel.getConfigId(), adLevel.getLevelOrder(), null))
        {
            return AjaxResult.error("该配置下层级" + adLevel.getLevelOrder() + "已存在，不允许重复");
        }
        adLevel.setCreateBy(getUsername());
        adLevel.setDelFlag("0");
        return toAjax(adLevelService.insertAdLevel(adLevel));
    }

    /**
     * 修改广告层级
     */
    @ApiOperation("修改广告层级")
    @Log(title = "广告层级", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody AdLevel adLevel)
    {
        // 验证层级唯一性（排除自身）
        if (adLevelService.checkLevelExists(adLevel.getConfigId(), adLevel.getLevelOrder(), adLevel.getId()))
        {
            return AjaxResult.error("该配置下层级" + adLevel.getLevelOrder() + "已存在，不允许重复");
        }
        adLevel.setUpdateBy(getUsername());
        return toAjax(adLevelService.updateAdLevel(adLevel));
    }

    /**
     * 删除广告层级
     */
    @ApiOperation("删除广告层级")
    @Log(title = "广告层级", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(adLevelService.deleteAdLevelByIds(ids));
    }
}

