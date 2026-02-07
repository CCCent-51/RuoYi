package com.ruoyi.web.controller.baseconfig;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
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
import com.ruoyi.system.domain.QuickApp;
import com.ruoyi.system.service.IQuickAppService;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

@Api(tags = "快应用管理-应用列表")
@RestController
@RequestMapping("/baseconfig/quickapp")
public class QuickAppController extends BaseController {

    @Autowired
    private IQuickAppService quickAppService;

    @ApiOperation("查询应用列表")
    @GetMapping("/list")
    public TableDataInfo list(QuickApp quickApp) {
        startPage();
        List<QuickApp> list = quickAppService.selectQuickAppList(quickApp);
        return getDataTable(list);
    }

    @ApiOperation("搜索应用(下拉选择用)")
    @GetMapping("/search")
    public AjaxResult search(String keyword) {
        QuickApp query = new QuickApp();
        query.setParams(new java.util.HashMap<>());
        query.getParams().put("keyword", keyword);
        return AjaxResult.success(quickAppService.selectQuickAppList(query));
    }

    @ApiOperation("查询应用详情")
    @GetMapping("/{appId}")
    public AjaxResult getInfo(@PathVariable Long appId) {
        return success(quickAppService.selectQuickAppByAppId(appId));
    }

    @Log(title = "应用列表", businessType = BusinessType.INSERT)
    @ApiOperation("新增应用")
    @PostMapping
    public AjaxResult add(@RequestBody QuickApp quickApp) {
        if (quickApp == null || !StringUtils.hasText(quickApp.getAppBundle())) {
            return AjaxResult.error("应用包名不能为空");
        }
        if (quickAppService.checkBundleExists(quickApp.getAppBundle(), null)) {
            return AjaxResult.error("应用包名已存在，请更换");
        }
        if (quickAppService.checkBundleShortExists(quickApp.getAppBundleShort(), null)) {
            return AjaxResult.error("包名缩写已存在，请更换");
        }
        int now = (int) (System.currentTimeMillis() / 1000);
        quickApp.setCreateTimeUnix(now);
        quickApp.setUpdateTimeUnix(now);
        return toAjax(quickAppService.insertQuickApp(quickApp));
    }

    @Log(title = "应用列表", businessType = BusinessType.UPDATE)
    @ApiOperation("修改应用")
    @PutMapping
    public AjaxResult edit(@RequestBody QuickApp quickApp) {
        if (quickApp == null || quickApp.getAppId() == null) {
            return AjaxResult.error("应用id不能为空");
        }
        QuickApp old = quickAppService.selectQuickAppByAppId(quickApp.getAppId());
        if (old == null) {
            return AjaxResult.error("应用不存在");
        }
        if (StringUtils.hasText(quickApp.getAppBundle()) && !quickApp.getAppBundle().equals(old.getAppBundle())) {
            return AjaxResult.error("应用包名不允许修改");
        }
        if (quickAppService.checkBundleShortExists(quickApp.getAppBundleShort(), quickApp.getAppId())) {
            return AjaxResult.error("包名缩写已存在，请更换");
        }
        int now = (int) (System.currentTimeMillis() / 1000);
        quickApp.setUpdateTimeUnix(now);
        return toAjax(quickAppService.updateQuickApp(quickApp));
    }

    @Log(title = "应用列表", businessType = BusinessType.DELETE)
    @ApiOperation("删除应用")
    @DeleteMapping("/{appIds}")
    public AjaxResult remove(@PathVariable Long[] appIds) {
        if (appIds == null || appIds.length == 0) {
            return AjaxResult.error("删除id不能为空");
        }
        int now = (int) (System.currentTimeMillis() / 1000);
        if (appIds.length == 1) {
            QuickApp quickApp = new QuickApp();
            quickApp.setAppId(appIds[0]);
            quickApp.setUpdateTimeUnix(now);
            return toAjax(quickAppService.deleteQuickAppByAppId(appIds[0]));
        }
        return toAjax(quickAppService.deleteQuickAppByAppIds(appIds));
    }
}

