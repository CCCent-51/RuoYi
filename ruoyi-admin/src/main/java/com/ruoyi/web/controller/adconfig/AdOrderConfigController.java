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
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.system.domain.AdOrderConfig;
import com.ruoyi.system.service.IAdOrderConfigService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

/**
 * 广告顺序配置 信息操作处理
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
@Api(tags = "广告顺序配置管理")
@RestController
@RequestMapping("/adconfig")
public class AdOrderConfigController extends BaseController
{
    @Autowired
    private IAdOrderConfigService adOrderConfigService;

    /**
     * 查询广告顺序配置列表
     */
    @ApiOperation("查询广告顺序配置列表")
    @GetMapping("/list")
    public TableDataInfo list(AdOrderConfig adOrderConfig)
    {
        startPage();
        if (adOrderConfig.getKeyword() != null && adOrderConfig.getKeyword().matches("\\d+")) {
            adOrderConfig.setKeywordId(Long.parseLong(adOrderConfig.getKeyword()));
        }
        List<AdOrderConfig> list = adOrderConfigService.selectAdOrderConfigList(adOrderConfig);
        return getDataTable(list);
    }

    /**
     * 获取广告顺序配置详细信息
     */
    @ApiOperation("查询广告顺序配置详细")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(adOrderConfigService.selectAdOrderConfigById(id));
    }

    /**
     * 新增广告顺序配置
     */
    @ApiOperation("新增广告顺序配置")
    @Log(title = "广告顺序配置", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody AdOrderConfig adOrderConfig)
    {
        adOrderConfig.setCreateBy(getUsername());
        adOrderConfig.setValid(1);
        return toAjax(adOrderConfigService.insertAdOrderConfig(adOrderConfig));
    }

    /**
     * 修改广告顺序配置
     */
    @ApiOperation("修改广告顺序配置")
    @Log(title = "广告顺序配置", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody AdOrderConfig adOrderConfig)
    {
        adOrderConfig.setUpdateBy(getUsername());
        return toAjax(adOrderConfigService.updateAdOrderConfig(adOrderConfig));
    }

    /**
     * 删除广告顺序配置
     */
    @ApiOperation("删除广告顺序配置")
    @Log(title = "广告顺序配置", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(adOrderConfigService.deleteAdOrderConfigByIds(ids));
    }
}

