package com.ruoyi.system.service;

import com.ruoyi.system.domain.VcodeTemplate;

import java.util.List;

public interface VcodeTemplateService {
    List<VcodeTemplate> getAllTemplates();
    VcodeTemplate getTemplateById(Integer id);
    boolean saveTemplate(VcodeTemplate template);
    boolean updateTemplate(VcodeTemplate template);
    boolean deleteTemplate(Integer id);
}
