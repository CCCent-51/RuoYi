package com.ruoyi.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.system.domain.SysUserConfigMain;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 用户配置主表Mapper
 */
public interface SysUserConfigMainMapper extends BaseMapper<SysUserConfigMain> {
    /**
     * 根据用户名+配置类型查询主表记录
     * @param username 用户名
     * @param configType 配置类型
     * @return 主表实体
     */
    SysUserConfigMain selectByUsernameAndType(@Param("username") String username, @Param("configType") String configType);

    /**
     * 新增/更新主表（UPSERT）
     * @param main 主表实体
     * @return 影响行数
     */
    int upsertByUsernameAndType(SysUserConfigMain main);

    /**
     * 根据用户名查询所有主表记录
     * @param username 用户名
     * @return 主表列表
     */
    List<SysUserConfigMain> selectListByUsername(@Param("username") String username);
}