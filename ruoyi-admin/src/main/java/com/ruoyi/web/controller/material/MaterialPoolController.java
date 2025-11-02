package com.ruoyi.web.controller.material;

import java.util.Arrays;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.file.FileUploadUtils;
import com.ruoyi.common.utils.file.MimeTypeUtils;
import com.ruoyi.framework.config.ServerConfig;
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

    @Autowired
    private ServerConfig serverConfig;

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
        // 验证标题是否已存在
        if (materialPoolService.checkTitleExists(materialPool.getTitle(), null))
        {
            return AjaxResult.error("素材标题已存在，不允许重复");
        }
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
        // 验证标题是否已存在（排除自身）
        if (materialPoolService.checkTitleExists(materialPool.getTitle(), materialPool.getMaterialId()))
        {
            return AjaxResult.error("素材标题已存在，不允许重复");
        }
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

    /**
     * 上传素材图片
     */
    @ApiOperation("上传素材图片")
    @Log(title = "素材池", businessType = BusinessType.OTHER)
    @PostMapping("/upload")
    public AjaxResult uploadFile(@RequestParam("file") MultipartFile file,
                                @RequestParam("materialType") String materialType) throws Exception
    {
        try
        {
            // 验证文件类型：只支持jpg、png、gif
            String[] allowedExtensions = { "jpg", "jpeg", "png", "gif" };
            String extension = FileUploadUtils.getExtension(file);
            if (!Arrays.asList(allowedExtensions).contains(extension.toLowerCase()))
            {
                return AjaxResult.error("只支持上传jpg/png/gif文件");
            }

            // 验证文件大小（2MB = 2097152字节）
            long maxSize = 2 * 1024 * 1024; // 2MB
            if (file.getSize() > maxSize)
            {
                return AjaxResult.error("文件大小不能超过2MB");
            }

            // 确定存储目录：materialType为"0"表示background，为"1"表示popup
            String materialTypeDir = "0".equals(materialType) ? "background" : "popup";
            String baseDir = RuoYiConfig.getUploadPath() + "/material/" + materialTypeDir;

            // 上传文件（使用UUID命名，会自动创建日期目录）
            // FileUploadUtils.upload返回的是相对于/profile的完整路径，格式：/profile/upload/material/{materialType}/yyyy/MM/dd/filename.ext
            String fileName = FileUploadUtils.upload(baseDir, file, MimeTypeUtils.IMAGE_EXTENSION, true);

            // 返回结果
            AjaxResult ajax = AjaxResult.success();
            ajax.put("url", serverConfig.getUrl() + fileName);
            ajax.put("fileName", fileName);
            ajax.put("fileSize", file.getSize());
            ajax.put("fileExt", extension);
            return ajax;
        }
        catch (Exception e)
        {
            return AjaxResult.error("上传失败：" + e.getMessage());
        }
    }
}
