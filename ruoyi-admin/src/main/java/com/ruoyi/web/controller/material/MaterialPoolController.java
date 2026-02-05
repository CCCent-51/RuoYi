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
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.file.MimeTypeUtils;
import com.ruoyi.common.utils.file.FileUploadUtils;
import com.ruoyi.common.utils.oss.OssService;
import com.ruoyi.system.domain.MaterialPool;
import com.ruoyi.system.service.IMaterialPoolService;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

@Api(tags = "素材池管理")
@RestController
@RequestMapping("/material/pool")
public class MaterialPoolController extends BaseController {
    @Autowired
    private IMaterialPoolService materialPoolService;

    @Autowired
    private OssService ossService;

    // ---------------- 查询 -----------------
    @ApiOperation("查询素材池列表")
    @GetMapping("/list")
    public TableDataInfo list(MaterialPool materialPool) {
        startPage();
        List<MaterialPool> list = materialPoolService.selectMaterialPoolList(materialPool);
        return getDataTable(list);
    }

    @ApiOperation("查询素材池详细")
    @GetMapping("/{materialId}")
    public AjaxResult getInfo(@PathVariable Integer materialId) {
        return success(materialPoolService.selectMaterialPoolByMaterialId(materialId));
    }

    // ---------------- 新增 / 修改 -----------------
    @Log(title = "素材池", businessType = BusinessType.INSERT)
    @ApiOperation("新增素材池")
    @PostMapping
    public AjaxResult add(@RequestBody MaterialPool materialPool) {
        if (materialPoolService.checkTitleExists(materialPool.getTitle(), null)) {
            return AjaxResult.error("素材标题已存在，不允许重复");
        }
        materialPool.setCreateBy(getUsername());
        return toAjax(materialPoolService.insertMaterialPool(materialPool));
    }

    @Log(title = "素材池", businessType = BusinessType.UPDATE)
    @ApiOperation("修改素材池")
    @PutMapping
    public AjaxResult edit(@RequestBody MaterialPool materialPool) {
        if (materialPoolService.checkTitleExists(materialPool.getTitle(), materialPool.getMaterialId())) {
            return AjaxResult.error("素材标题已存在，不允许重复");
        }
        materialPool.setUpdateBy(getUsername());
        return toAjax(materialPoolService.updateMaterialPool(materialPool));
    }

    // ---------------- 删除 -----------------
    @Log(title = "素材池", businessType = BusinessType.DELETE)
    @ApiOperation("删除素材池")
    @DeleteMapping("/{materialIds}")
    public AjaxResult remove(@PathVariable Integer[] materialIds) {
        return toAjax(materialPoolService.deleteMaterialPoolByMaterialIds(materialIds));
    }

    // ---------------- 上传 -----------------
    @Log(title = "素材池", businessType = BusinessType.OTHER)
    @ApiOperation("上传素材图片")
    @PostMapping("/upload")
    public AjaxResult uploadFile(@RequestParam("file") MultipartFile file,
                                 @RequestParam("materialType") String materialType) throws Exception {
        // 校验类型
        String[] allowed = {"jpg", "jpeg", "png", "gif", "webp"};
        String ext = FileUploadUtils.getExtension(file);
        if (!Arrays.asList(allowed).contains(ext.toLowerCase())) {
            return AjaxResult.error("只支持上传jpg/png/gif/webp文件");
        }
        // 2M 限制
        if (file.getSize() > 2 * 1024 * 1024) {
            return AjaxResult.error("文件大小不能超过2MB");
        }
        String dir = "material/" + ("0".equals(materialType) ? "background" : "popup");
        String objectKey = ossService.upload(file, dir);
        String url = ossService.getUrl(objectKey);
        AjaxResult ajax = AjaxResult.success();
        ajax.put("url", url);
        ajax.put("objectKey", objectKey);
        ajax.put("fileSize", file.getSize());
        ajax.put("originalFilename", file.getOriginalFilename());
        return ajax;
    }
}
