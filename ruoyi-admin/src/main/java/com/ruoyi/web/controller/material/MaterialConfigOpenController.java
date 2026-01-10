package com.ruoyi.web.controller.material;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.domain.vo.MaterialConfigVO;
import com.ruoyi.system.service.IMaterialConfigService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.constant.OpenWebStatus;

/**
 * 素材配置开放接口 信息操作处理
 *
 * @author ruoyi
 * @date 2025-01-01
 */
@Api(tags = "素材配置开放接口")
@RestController
@Anonymous
@RequestMapping("/open/material/config")
public class MaterialConfigOpenController extends BaseController
{
    @Autowired
    private IMaterialConfigService materialConfigService;

    /**
     * 查询素材配置（开放接口，无需登录认证）
     * 根据快应用包名和厂商查询素材配置信息
     * 如果两个参数都为空，则返回ID最小的一条配置
     * 如果有参数但匹配不到，则兜底返回ID最小的一条配置
     * @return 素材配置信息
     */
    @ApiOperation("查询素材配置（开放接口）")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "appBundle", value = "快应用包名", dataType = "String", dataTypeClass = String.class, paramType = "query"),
        @ApiImplicitParam(name = "manufacturer", value = "厂商（1：荣耀，2：VIVO，3：华为，4：OPPO，5：小米）", dataType = "Integer", dataTypeClass = Integer.class, paramType = "query")
    })
    @GetMapping("/query")
    public R<MaterialConfigVO> query(@RequestParam(required = false) String appBundle,
                           @RequestParam(required = false) Integer manufacturer)
    {
        return OpenWebStatus.SUCCESS.buildSuccess(materialConfigService.selectMaterialConfigForOpenApi(appBundle, manufacturer));
    }
}
