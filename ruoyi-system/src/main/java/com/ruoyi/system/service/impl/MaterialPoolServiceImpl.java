package com.ruoyi.system.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import com.ruoyi.system.domain.MaterialPool;
import com.ruoyi.system.mapper.MaterialPoolMapper;
import com.ruoyi.system.mapper.MaterialConfigRelationMapper;
import com.ruoyi.system.service.IMaterialPoolService;
import com.ruoyi.common.utils.oss.OssService;
import com.ruoyi.common.config.OssProperties;


@Service
public class MaterialPoolServiceImpl implements IMaterialPoolService {
    @Autowired
    private MaterialPoolMapper materialPoolMapper;
    @Autowired
    private MaterialConfigRelationMapper materialConfigRelationMapper;
    @Autowired
    private OssService ossService;
    @Autowired
    private OssProperties ossProps;

    private void fillDefaultBucket(MaterialPool entity) {
        if (entity != null && !org.springframework.util.StringUtils.hasText(entity.getOssBucket())) {
            entity.setOssBucket(ossProps.getBucketName());
        }
    }

    @Override
    public MaterialPool selectMaterialPoolByMaterialId(Integer materialId) {
        return materialPoolMapper.selectMaterialPoolByMaterialId(materialId);
    }

    @Override
    public List<MaterialPool> selectMaterialPoolList(MaterialPool materialPool) {
        return materialPoolMapper.selectMaterialPoolList(materialPool);
    }

    @Override
    public int insertMaterialPool(MaterialPool materialPool) {
        fillDefaultBucket(materialPool);
        return materialPoolMapper.insertMaterialPool(materialPool);
    }

    @Override
    public int updateMaterialPool(MaterialPool materialPool) {
        // 拉取旧记录对比 objectKey
        MaterialPool old = materialPoolMapper.selectMaterialPoolByMaterialId(materialPool.getMaterialId());
        fillDefaultBucket(materialPool);
        int rows = materialPoolMapper.updateMaterialPool(materialPool);
        if (rows > 0 && old != null) {
            String oldKey = old.getOssObject();
            String newKey = materialPool.getOssObject();
            if (StringUtils.hasText(oldKey) && !oldKey.equals(newKey)) {
                ossService.delete(oldKey);
            }
        }
        return rows;
    }

    @Transactional
    @Override
    public int deleteMaterialPoolByMaterialIds(Integer[] materialIds) {
        for (Integer id : materialIds) {
            MaterialPool pool = materialPoolMapper.selectMaterialPoolByMaterialId(id);
            if (pool != null && StringUtils.hasText(pool.getOssObject())) {
                ossService.delete(pool.getOssObject());
            }
        }
        materialConfigRelationMapper.deleteMaterialConfigRelationByMaterialIds(materialIds);
        return materialPoolMapper.deleteMaterialPoolByMaterialIds(materialIds);
    }

    @Transactional
    @Override
    public int deleteMaterialPoolByMaterialId(Integer materialId) {
        MaterialPool pool = materialPoolMapper.selectMaterialPoolByMaterialId(materialId);
        if (pool != null && StringUtils.hasText(pool.getOssObject())) {
            ossService.delete(pool.getOssObject());
        }
        materialConfigRelationMapper.deleteMaterialConfigRelationByMaterialId(materialId);
        return materialPoolMapper.deleteMaterialPoolByMaterialId(materialId);
    }

    @Override
    public boolean checkTitleExists(String title, Integer excludeMaterialId) {
        MaterialPool existing = materialPoolMapper.selectMaterialPoolByTitle(title);
        if (existing == null) return false;
        return !(excludeMaterialId != null && existing.getMaterialId().equals(excludeMaterialId));
    }
}
