package com.ruoyi.web.controller.launch;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.system.domain.QuickAppUser;
import com.ruoyi.system.domain.dto.CallbackListQueryDTO;
import com.ruoyi.system.domain.dto.CallbackPushRequestDTO;
import com.ruoyi.system.domain.vo.CallbackPushResultVO;
import com.ruoyi.system.service.ICallbackListService;
import com.ruoyi.system.service.IUserCallbackService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

/**
 * 回传列表
 */
@Api(tags = "回传列表")
@RestController
@RequestMapping("/callback")
public class CallbackController extends BaseController
{
    @Autowired
    private ICallbackListService callbackListService;

    @Autowired
    private IUserCallbackService userCallbackService;

    /**
     * 分页查询
     */
    @ApiOperation("分页查询回传列表")
    @GetMapping("/list")
    public TableDataInfo list(CallbackListQueryDTO query)
    {
        startPage();
        List<QuickAppUser> list = callbackListService.selectCallbackList(query);
        return getDataTable(list);
    }

    /**
     * 手动推送（单个/批量共用）
     */
    @ApiOperation("手动推送")
    @PostMapping("/push")
    public AjaxResult push(@RequestBody CallbackPushRequestDTO request)
    {
        if (request == null || request.getIds() == null || request.getIds().isEmpty())
        {
            return AjaxResult.error("ids不能为空");
        }
        if (request.getIds().size() > 50)
        {
            return AjaxResult.error("单次最多推送50条");
        }

        CallbackPushResultVO result = userCallbackService.manualPush(request.getIds());
        return AjaxResult.success(result);
    }
}

