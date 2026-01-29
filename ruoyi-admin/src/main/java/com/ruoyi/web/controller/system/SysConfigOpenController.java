package com.ruoyi.web.controller.system;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.constant.OpenWebStatus;
import com.ruoyi.system.service.ISysConfigService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiImplicitParam;
import com.ruoyi.common.annotation.Anonymous;

/**
 * 参数配置开放接口 信息操作处理
 *
 * @author ruoyi
 * @date 2025-01-01
 */
@Api(tags = "参数配置开放接口")
@RestController
@Anonymous
@RequestMapping("/open/system/config")
public class SysConfigOpenController extends BaseController
{
    @Autowired
    private ISysConfigService configService;

    /**
     * 批量查询参数配置（开放接口，无需登录认证）
     * 根据参数键名列表批量查询参数配置信息
     *
     * @param configKeys 参数键名列表
     * @return 参数键值对，key为参数键名，value为参数值
     */
    @ApiOperation("批量查询参数配置（开放接口）")
    @ApiImplicitParam(name = "configKeys", value = "参数键名列表", dataType = "array", dataTypeClass = String.class, paramType = "query", allowMultiple = true)
    @GetMapping("/batchQuery")
    public R<Map<String, String>> batchQuery(@RequestParam List<String> configKeys)
    {
        // 入参兜底校验：最多支持 20 个 key，避免恶意或误用导致压力过大
        if (configKeys != null && configKeys.size() > 20)
        {
            return R.fail(OpenWebStatus.ERROR.getCode(), "参数数量最多支持20个");
        }

        Map<String, String> result = configService.selectConfigByKeys(configKeys);
        return OpenWebStatus.SUCCESS.buildSuccess(result);
    }
}
