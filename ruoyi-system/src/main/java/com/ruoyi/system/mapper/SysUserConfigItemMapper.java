package com.ruoyi.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.system.domain.SysUserConfigItem;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 用户配置项明细表Mapper
 */
public interface SysUserConfigItemMapper extends BaseMapper<SysUserConfigItem> {
    /**
     * 根据主表ID查询所有配置项
     * @param configMainId 主表ID
     * @return 配置项列表
     */
    List<SysUserConfigItem> selectListByConfigMainId(@Param("configMainId") Long configMainId);

    /**
     * 批量插入配置项
     * @param itemList 配置项列表
     * @return 影响行数
     */
    int batchInsert(@Param("itemList") List<SysUserConfigItem> itemList);

    /**
     * 根据主表ID删除所有配置项
     * @param configMainId 主表ID
     * @return 影响行数
     */
    int deleteByConfigMainId(@Param("configMainId") Long configMainId);
}