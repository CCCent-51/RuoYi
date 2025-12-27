package com.ruoyi.web.controller.adslot;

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
import com.ruoyi.system.domain.AdSlot;
import com.ruoyi.system.service.IAdSlotService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

/**
 * 广告位 信息操作处理
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
@Api(tags = "广告位管理")
@RestController
@RequestMapping("/adslot")
public class AdSlotController extends BaseController
{
    @Autowired
    private IAdSlotService adSlotService;

    /**
     * 查询广告位列表
     */
    @ApiOperation("查询广告位列表")
    @GetMapping("/list")
    public TableDataInfo list(AdSlot adSlot)
    {
        startPage();
        List<AdSlot> list = adSlotService.selectAdSlotList(adSlot);
        return getDataTable(list);
    }

    /**
     * 获取广告位详细信息
     */
    @ApiOperation("查询广告位详细")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(adSlotService.selectAdSlotById(id));
    }

    /**
     * 新增广告位
     */
    @ApiOperation("新增广告位")
    @Log(title = "广告位", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody AdSlot adSlot)
    {
        logger.debug("AdSlotController.add received AdSlot: {}", adSlot);
        // 验证广告位ID是否已存在
        if (adSlotService.checkSlotIdExists(adSlot.getSlotId(), null))
        {
            return AjaxResult.error("广告位ID已存在，不允许重复");
        }
        adSlot.setCreateBy(getUsername());
        adSlot.setDelFlag("0");
        return toAjax(adSlotService.insertAdSlot(adSlot));
    }

    /**
     * 修改广告位
     */
    @ApiOperation("修改广告位")
    @Log(title = "广告位", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody AdSlot adSlot)
    {
        logger.debug("AdSlotController.edit received AdSlot: {}", adSlot);
        // 验证广告位ID是否已存在（排除自身）
        if (adSlotService.checkSlotIdExists(adSlot.getSlotId(), adSlot.getId()))
        {
            return AjaxResult.error("广告位ID已存在，不允许重复");
        }
        adSlot.setUpdateBy(getUsername());
        return toAjax(adSlotService.updateAdSlot(adSlot));
    }

    /**
     * 删除广告位
     */
    @ApiOperation("删除广告位")
    @Log(title = "广告位", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(adSlotService.deleteAdSlotByIds(ids));
    }
}

