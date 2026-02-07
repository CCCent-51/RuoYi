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
import com.ruoyi.system.domain.QuickApp;
import com.ruoyi.system.service.IAdSlotService;
import com.ruoyi.system.service.IQuickAppService;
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

    @Autowired
    private IQuickAppService quickAppService;

    /**
     * 查询广告位列表
     */
    @ApiOperation("查询广告位列表")
    @GetMapping("/list")
    public TableDataInfo list(AdSlot adSlot, @org.springframework.web.bind.annotation.RequestParam(value = "adSlotIds", required = false) String adSlotIds)
    {
        // 支持通过请求参数 adSlotIds 传入逗号分隔的 adSlotId 列表进行精确查询
        if (adSlotIds != null && !adSlotIds.isEmpty()) {
            adSlot.setAdSlotIds(adSlotIds);
        }
        startPage();
        List<AdSlot> list = adSlotService.selectAdSlotListForManagement(adSlot);
        return getDataTable(list);
    }

    /**
     * 获取广告位详细信息
     */
    @ApiOperation("查询广告位详细")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(adSlotService.selectAdSlotByIdForManagement(id));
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
        // 所属快应用必填校验
        if (adSlot.getAppId() == null)
        {
            return AjaxResult.error("所属快应用不能为空");
        }
        QuickApp quickApp = quickAppService.selectQuickAppByAppId(adSlot.getAppId());
        if (quickApp == null)
        {
            return AjaxResult.error("所属快应用不存在或已删除");
        }

        // 验证联盟广告位ID是否已存在
        if (adSlotService.checkAdnSlotIdExists(adSlot.getAdnSlotId(), null))
        {
            return AjaxResult.error("联盟广告位ID已存在，不允许重复");
        }
        adSlot.setCreateBy(getUsername());
        adSlot.setValid(1);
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
        // 所属快应用必填校验
        if (adSlot.getAppId() == null)
        {
            return AjaxResult.error("所属快应用不能为空");
        }
        QuickApp quickApp = quickAppService.selectQuickAppByAppId(adSlot.getAppId());
        if (quickApp == null)
        {
            return AjaxResult.error("所属快应用不存在或已删除");
        }

        // 验证联盟广告位ID是否已存在（排除自身）
        if (adSlotService.checkAdnSlotIdExists(adSlot.getAdnSlotId(), adSlot.getAdSlotId()))
        {
            return AjaxResult.error("联盟广告位ID已存在，不允许重复");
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

