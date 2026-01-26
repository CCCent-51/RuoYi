package com.ruoyi.web.controller.source;

import com.ruoyi.common.annotation.RequiresLicense;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.domain.VcodeTemplate;
import com.ruoyi.system.service.VcodeTemplateService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/system/vcode/template")
@RequiredArgsConstructor
public class VcodeTemplateController {
    
    private final VcodeTemplateService vcodeTemplateService;

    @RequiresLicense
    @GetMapping("/list")
    public R<List<VcodeTemplate>> getAllTemplates() {
        return R.ok(vcodeTemplateService.getAllTemplates());
    }

    @RequiresLicense
    @GetMapping("/{id}")
    public R<VcodeTemplate> getTemplateById(@PathVariable Integer id) {
        return R.ok(vcodeTemplateService.getTemplateById(id));
    }

    @RequiresLicense
    @PostMapping
    public R<Boolean> saveTemplate(@RequestBody VcodeTemplate template) {
        boolean result = vcodeTemplateService.saveTemplate(template);
        return result ? R.ok(true) : R.fail("保存失败");
    }

    @RequiresLicense
    @PutMapping
    public R<Boolean> updateTemplate(@RequestBody VcodeTemplate template) {
        boolean result = vcodeTemplateService.updateTemplate(template);
        return result ? R.ok(true) : R.fail("更新失败");
    }

    @RequiresLicense
    @DeleteMapping("/{id}")
    public R<Boolean> deleteTemplate(@PathVariable Integer id) {
        boolean result = vcodeTemplateService.deleteTemplate(id);
        return result ? R.ok(true) : R.fail("删除失败");
    }
}