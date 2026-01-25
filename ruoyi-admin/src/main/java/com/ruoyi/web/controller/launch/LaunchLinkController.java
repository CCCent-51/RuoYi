package com.ruoyi.web.controller.launch;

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
import com.ruoyi.system.domain.LaunchLink;
import com.ruoyi.system.service.ILaunchLinkService;
import com.ruoyi.system.service.ICallbackStatisticsService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
// date computation moved to service
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Objects;

/**
 * 投放链接 信息操作处理
 * 
 * @author ruoyi
 * @date 2026-01-17
 */
@Api(tags = "投放链接管理")
@RestController
@RequestMapping("/launch/link")
public class LaunchLinkController extends BaseController
{
    private static final Logger log = LoggerFactory.getLogger(LaunchLinkController.class);

    @Autowired
    private ILaunchLinkService launchLinkService;

    @Autowired
    private ICallbackStatisticsService callbackStatisticsService;

    /**
     * 查询投放链接列表
     */
    @ApiOperation("查询投放链接列表")
    @GetMapping("/list")
    public TableDataInfo list(LaunchLink launchLink)
    {
        startPage();
        List<LaunchLink> list = launchLinkService.selectLaunchLinkList(launchLink);
        return getDataTable(list);
    }

    /**
     * 获取投放链接详细信息
     */
    @ApiOperation("查询投放链接详细")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(launchLinkService.selectLaunchLinkById(id));
    }

    /**
     * 新增投放链接
     */
    @ApiOperation("新增投放链接")
    @Log(title = "投放链接", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody LaunchLink launchLink)
    {
        // 检查 linkId 是否重复
        if (launchLinkService.checkLinkIdExists(launchLink.getLinkId(), null))
        {
            return AjaxResult.error("链接ID重复，请更换");
        }
        launchLink.setCreateBy(getUsername());
        long now = System.currentTimeMillis() / 1000;
        launchLink.setCreateTimeUnix(now);
        launchLink.setUpdateTimeUnix(now);
        return toAjax(launchLinkService.insertLaunchLink(launchLink));
    }

    /**
     * 修改投放链接
     */
    @ApiOperation("修改投放链接")
    @Log(title = "投放链接", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody LaunchLink launchLink)
    {
        // 检查 linkId 是否重复（排除自身）
        if (launchLinkService.checkLinkIdExists(launchLink.getLinkId(), launchLink.getId()))
        {
            return AjaxResult.error("链接ID重复，请更换");
        }
        // 如果 linkConfigId 发生变更，则将该链接当天的 callback_statistics 置为无效（valid = NULL）
        LaunchLink existing = launchLinkService.selectLaunchLinkById(launchLink.getId());
        if (existing != null && !Objects.equals(existing.getLinkConfigId(), launchLink.getLinkConfigId()))
        {
            String linkId = launchLink.getLinkId();
            if (linkId != null)
            {
                try
                {
                    java.util.List<String> linkIds = new java.util.ArrayList<>();
                    linkIds.add(linkId);
                    int updated = callbackStatisticsService.invalidateByLinkIdsToday(linkIds);
                    log.info("LaunchLinkController.edit# 统计表被重置了（因为链接绑定的配置id变更了） linkId={} invalidated={}", linkId, updated);
                }
                catch (Exception e)
                {
                    log.error("LaunchLinkController.edit# 统计表重置sql执行出错 linkId={} msg={}", linkId, e.getMessage(), e);
                }
            }
        }

        launchLink.setUpdateBy(getUsername());
        launchLink.setUpdateTimeUnix(System.currentTimeMillis() / 1000);
        return toAjax(launchLinkService.updateLaunchLink(launchLink));
    }

    /**
     * 删除投放链接
     */
    @ApiOperation("删除投放链接")
    @Log(title = "投放链接", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(launchLinkService.deleteLaunchLinkByIds(ids));
    }
}


