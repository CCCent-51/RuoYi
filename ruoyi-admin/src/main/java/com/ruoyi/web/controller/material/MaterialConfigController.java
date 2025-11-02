package com.ruoyi.web.controller.material;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.domain.MaterialConfig;
import com.ruoyi.system.service.IMaterialConfigService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

/**
 * 素材配置 信息操作处理
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
@Api(tags = "素材配置管理")
@RestController
@RequestMapping("/material/config")
public class MaterialConfigController extends BaseController
{
    @Autowired
    private IMaterialConfigService materialConfigService;

    /**
     * 查询素材配置列表
     */
    @ApiOperation("查询素材配置列表")
    @GetMapping("/list")
    public TableDataInfo list(MaterialConfig materialConfig)
    {
        startPage();
        List<MaterialConfig> list = materialConfigService.selectMaterialConfigList(materialConfig);
        return getDataTable(list);
    }

    /**
     * 获取素材配置详细信息
     */
    @ApiOperation("查询素材配置详细")
    @GetMapping("/{configId}")
    public AjaxResult getInfo(@PathVariable("configId") Integer configId)
    {
        return success(materialConfigService.selectMaterialConfigByConfigId(configId));
    }

    /**
     * 新增素材配置
     */
    @ApiOperation("新增素材配置")
    @Log(title = "素材配置", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody Map<String, Object> params)
    {
        try
        {
            // 解析参数
            MaterialConfig materialConfig = JSON.parseObject(
                JSON.toJSONString(params.get("materialConfig")), MaterialConfig.class);
            
            // 解析背景图片素材ID数组
            Integer[] backgroundMaterialIds = null;
            if (params.get("backgroundMaterialIds") != null)
            {
                JSONArray bgArray = JSON.parseArray(JSON.toJSONString(params.get("backgroundMaterialIds")));
                if (bgArray != null && !bgArray.isEmpty())
                {
                    backgroundMaterialIds = bgArray.toArray(new Integer[0]);
                }
            }
            
            // 解析弹窗图片素材ID数组
            Integer[] popupMaterialIds = null;
            if (params.get("popupMaterialIds") != null)
            {
                JSONArray popupArray = JSON.parseArray(JSON.toJSONString(params.get("popupMaterialIds")));
                if (popupArray != null && !popupArray.isEmpty())
                {
                    popupMaterialIds = popupArray.toArray(new Integer[0]);
                }
            }
            
            if (materialConfig == null)
            {
                return error("素材配置信息不能为空");
            }
            
            materialConfig.setCreateBy(getUsername());
            return toAjax(materialConfigService.insertMaterialConfig(
                materialConfig, backgroundMaterialIds, popupMaterialIds));
        }
        catch (Exception e)
        {
            return error("新增素材配置失败：" + e.getMessage());
        }
    }

    /**
     * 修改素材配置
     */
    @ApiOperation("修改素材配置")
    @Log(title = "素材配置", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody Map<String, Object> params)
    {
        try
        {
            // 解析参数
            MaterialConfig materialConfig = JSON.parseObject(
                JSON.toJSONString(params.get("materialConfig")), MaterialConfig.class);
            
            // 解析背景图片素材ID数组
            Integer[] backgroundMaterialIds = null;
            if (params.get("backgroundMaterialIds") != null)
            {
                JSONArray bgArray = JSON.parseArray(JSON.toJSONString(params.get("backgroundMaterialIds")));
                if (bgArray != null && !bgArray.isEmpty())
                {
                    backgroundMaterialIds = bgArray.toArray(new Integer[0]);
                }
            }
            
            // 解析弹窗图片素材ID数组
            Integer[] popupMaterialIds = null;
            if (params.get("popupMaterialIds") != null)
            {
                JSONArray popupArray = JSON.parseArray(JSON.toJSONString(params.get("popupMaterialIds")));
                if (popupArray != null && !popupArray.isEmpty())
                {
                    popupMaterialIds = popupArray.toArray(new Integer[0]);
                }
            }
            
            if (materialConfig == null || StringUtils.isNull(materialConfig.getConfigId()))
            {
                return error("素材配置ID不能为空");
            }
            
            materialConfig.setUpdateBy(getUsername());
            return toAjax(materialConfigService.updateMaterialConfig(
                materialConfig, backgroundMaterialIds, popupMaterialIds));
        }
        catch (Exception e)
        {
            return error("修改素材配置失败：" + e.getMessage());
        }
    }

    /**
     * 删除素材配置
     */
    @ApiOperation("删除素材配置")
    @Log(title = "素材配置", businessType = BusinessType.DELETE)
    @DeleteMapping("/{configIds}")
    public AjaxResult remove(@PathVariable Integer[] configIds)
    {
        return toAjax(materialConfigService.deleteMaterialConfigByConfigIds(configIds));
    }
}
