package com.ruoyi.web.controller.material;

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
import com.ruoyi.system.domain.MaterialPool;
import com.ruoyi.system.service.IMaterialPoolService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

/**
 * 素材池 信息操作处理
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
@Api(tags = "素材池管理")
@RestController
@RequestMapping("/material/pool")
public class MaterialPoolController extends BaseController
{
    @Autowired
    private IMaterialPoolService materialPoolService;

    /**
     * 查询素材池列表
     */
    @ApiOperation("查询素材池列表")
    @GetMapping("/list")
    public TableDataInfo list(MaterialPool materialPool)
    {
        startPage();
        List<MaterialPool> list = materialPoolService.selectMaterialPoolList(materialPool);
        return getDataTable(list);
    }

    /**
     * 获取素材池详细信息
     */
    @ApiOperation("查询素材池详细")
    @GetMapping("/{materialId}")
    public AjaxResult getInfo(@PathVariable("materialId") Integer materialId)
    {
        return success(materialPoolService.selectMaterialPoolByMaterialId(materialId));
    }

    /**
     * 新增素材池
     */
    @ApiOperation("新增素材池")
    @Log(title = "素材池", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody MaterialPool materialPool)
    {
        materialPool.setCreateBy(getUsername());
        return toAjax(materialPoolService.insertMaterialPool(materialPool));
    }

    /**
     * 修改素材池
     */
    @ApiOperation("修改素材池")
    @Log(title = "素材池", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody MaterialPool materialPool)
    {
        materialPool.setUpdateBy(getUsername());
        return toAjax(materialPoolService.updateMaterialPool(materialPool));
    }

    /**
     * 删除素材池
     */
    @ApiOperation("删除素材池")
    @Log(title = "素材池", businessType = BusinessType.DELETE)
    @DeleteMapping("/{materialIds}")
    public AjaxResult remove(@PathVariable Integer[] materialIds)
    {
        return toAjax(materialPoolService.deleteMaterialPoolByMaterialIds(materialIds));
    }
}
