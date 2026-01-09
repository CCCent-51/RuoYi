package com.ruoyi.system.service.impl;

import com.ruoyi.system.domain.VcodeTemplate;
import com.ruoyi.system.mapper.VcodeTemplateMapper;
import com.ruoyi.system.service.VcodeTemplateService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VcodeTemplateServiceImpl implements VcodeTemplateService {
    
    private final VcodeTemplateMapper vcodeTemplateMapper;
    
    @Override
    public List<VcodeTemplate> getAllTemplates() {
        return vcodeTemplateMapper.selectAll();
    }
    
    @Override
    public VcodeTemplate getTemplateById(Integer id) {
        return vcodeTemplateMapper.selectById(id);
    }
    
    @Override
    public boolean saveTemplate(VcodeTemplate template) {
        return vcodeTemplateMapper.insert(template) > 0;
    }
    
    @Override
    public boolean updateTemplate(VcodeTemplate template) {
        return vcodeTemplateMapper.update(template) > 0;
    }
    
    @Override
    public boolean deleteTemplate(Integer id) {
        return vcodeTemplateMapper.deleteById(id) > 0;
    }
}