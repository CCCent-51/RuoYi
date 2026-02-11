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
import com.ruoyi.system.domain.AdMatchStrategyConfig;
import com.ruoyi.system.domain.vo.AdMatchStrategyConfigVO;
import com.ruoyi.system.service.IAdMatchStrategyConfigService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

/**
 * 广告位匹配策略 信息操作处理
 * 
 * @author ruoyi
 * @date 2026-02-11
 */
@Api(tags = "广告位匹配策略管理")
@RestController
@RequestMapping("/adconfig/matchStrategy")
public class AdMatchStrategyConfigController extends BaseController
{
    @Autowired
    private IAdMatchStrategyConfigService adMatchStrategyConfigService;

    /**
     * 查询广告位匹配策略列表
     */
    @ApiOperation("查询广告位匹配策略列表")
    @GetMapping("/list")
    public TableDataInfo list(AdMatchStrategyConfig adMatchStrategyConfig)
    {
        startPage();
        List<AdMatchStrategyConfigVO> list = adMatchStrategyConfigService.selectAdMatchStrategyConfigList(adMatchStrategyConfig);
        return getDataTable(list);
    }

    /**
     * 获取广告位匹配策略详细信息
     */
    @ApiOperation("查询广告位匹配策略详细")
    @GetMapping("/{strategyId}")
    public AjaxResult getInfo(@PathVariable("strategyId") Long strategyId)
    {
        return success(adMatchStrategyConfigService.selectAdMatchStrategyConfigByStrategyId(strategyId));
    }

    /**
     * 新增广告位匹配策略
     */
    @ApiOperation("新增广告位匹配策略")
    @Log(title = "广告位匹配策略", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody AdMatchStrategyConfig adMatchStrategyConfig)
    {
        adMatchStrategyConfig.setCreateBy(getUsername());
        adMatchStrategyConfig.setUpdateBy(getUsername());
        return toAjax(adMatchStrategyConfigService.insertAdMatchStrategyConfig(adMatchStrategyConfig));
    }

    /**
     * 修改广告位匹配策略
     */
    @ApiOperation("修改广告位匹配策略")
    @Log(title = "广告位匹配策略", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody AdMatchStrategyConfig adMatchStrategyConfig)
    {
        adMatchStrategyConfig.setUpdateBy(getUsername());
        return toAjax(adMatchStrategyConfigService.updateAdMatchStrategyConfig(adMatchStrategyConfig));
    }

    /**
     * 删除广告位匹配策略
     */
    @ApiOperation("删除广告位匹配策略")
    @Log(title = "广告位匹配策略", businessType = BusinessType.DELETE)
    @DeleteMapping("/{strategyIds}")
    public AjaxResult remove(@PathVariable Long[] strategyIds)
    {
        return toAjax(adMatchStrategyConfigService.deleteAdMatchStrategyConfigByStrategyIds(strategyIds));
    }
}
