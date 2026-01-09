package com.ruoyi.system.mapper;

import com.ruoyi.system.domain.VcodeTemplate;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

public interface VcodeTemplateMapper {
    List<VcodeTemplate> selectAll();
    VcodeTemplate selectById(Integer id);
    int insert(VcodeTemplate template);
    int update(VcodeTemplate template);
    int deleteById(Integer id);
}