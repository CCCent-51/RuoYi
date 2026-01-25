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
import com.ruoyi.system.domain.LinkConfig;
import com.ruoyi.system.service.ILinkConfigService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import com.ruoyi.system.domain.LaunchLink;
import com.ruoyi.system.service.ILaunchLinkService;
import com.ruoyi.system.service.ICallbackStatisticsService;
import java.util.Objects;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.ZoneId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 链接配置 信息操作处理
 * 
 * @author ruoyi
 * @date 2026-01-17
 */
@Api(tags = "链接配置管理")
@RestController
@RequestMapping("/link/config")
public class LinkConfigController extends BaseController
{
	private static final Logger log = LoggerFactory.getLogger(LinkConfigController.class);

	@Autowired
	private ILinkConfigService linkConfigService;

	@Autowired
	private ILaunchLinkService launchLinkService;

	@Autowired
	private ICallbackStatisticsService callbackStatisticsService;

    /**
     * 查询链接配置列表
     */
    @ApiOperation("查询链接配置列表")
    @GetMapping("/list")
    public TableDataInfo list(LinkConfig linkConfig)
    {
        startPage();
        List<LinkConfig> list = linkConfigService.selectLinkConfigList(linkConfig);
        return getDataTable(list);
    }

    /**
     * 获取链接配置详细信息
     */
    @ApiOperation("查询链接配置详细")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(linkConfigService.selectLinkConfigById(id));
    }

    /**
     * 新增链接配置
     */
    @ApiOperation("新增链接配置")
    @Log(title = "链接配置", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody LinkConfig linkConfig)
    {
        linkConfig.setCreateBy(getUsername());
        // 设置秒级时间戳
        long now = System.currentTimeMillis() / 1000;
        linkConfig.setCreateTimeUnix(now);
        linkConfig.setUpdateTimeUnix(now);
        return toAjax(linkConfigService.insertLinkConfig(linkConfig));
    }

    /**
     * 修改链接配置
     */
    @ApiOperation("修改链接配置")
    @Log(title = "链接配置", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody LinkConfig linkConfig)
    {
		// Detect ratio change; if changed, invalidate today's callback_statistics for associated links
		LinkConfig existing = linkConfigService.selectLinkConfigById(linkConfig.getLinkConfigId());
		if (existing != null && !Objects.equals(existing.getRatio(), linkConfig.getRatio()))
		{
			try
			{
				LaunchLink q = new LaunchLink();
				q.setLinkConfigId(linkConfig.getLinkConfigId());
				List<LaunchLink> links = launchLinkService.selectLaunchLinkList(q);
				int totalInvalidated = 0;
				if (links != null && !links.isEmpty())
				{
					LocalDate today = LocalDate.now(ZoneId.systemDefault());
					int callbackDate = Integer.parseInt(today.format(DateTimeFormatter.BASIC_ISO_DATE));
					int nowSeconds = (int)(System.currentTimeMillis() / 1000L);
					for (LaunchLink l : links)
					{
						if (l == null) continue;
						String linkId = l.getLinkId();
						if (linkId == null) continue;
						try
						{
							int updated = callbackStatisticsService.invalidateByLinkIdAndDate(linkId, callbackDate, nowSeconds);
							totalInvalidated += updated;
						}
						catch (Exception e)
						{
							log.error("LinkConfigController.edit# invalidate_err linkConfigId={} linkId={} msg={}", linkConfig.getLinkConfigId(), linkId, e.getMessage());
						}
					}
				}
				log.info("LinkConfigController.edit# invalidate_callback_statistics linkConfigId={} invalidated={}", linkConfig.getLinkConfigId(), totalInvalidated);
			}
			catch (Exception ex)
			{
				log.error("LinkConfigController.edit# invalidate_callback_statistics_failed linkConfigId={} msg={}", linkConfig.getLinkConfigId(), ex.getMessage());
			}
		}

		linkConfig.setUpdateBy(getUsername());
		linkConfig.setUpdateTimeUnix(System.currentTimeMillis() / 1000);
		return toAjax(linkConfigService.updateLinkConfig(linkConfig));
    }

    /**
     * 删除链接配置
     */
    @ApiOperation("删除链接配置")
    @Log(title = "链接配置", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(linkConfigService.deleteLinkConfigByIds(ids));
    }
}


