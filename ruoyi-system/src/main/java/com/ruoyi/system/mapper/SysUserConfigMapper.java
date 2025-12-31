package com.ruoyi.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.system.domain.SysUserConfig;
import org.apache.ibatis.annotations.Param;

public interface SysUserConfigMapper extends BaseMapper<SysUserConfig> {
    /**
     * 按用户名查询用户配置
     * @param username 用户名
     * @return 该用户的配置信息
     */
    SysUserConfig selectByUsername(@Param("username") String username);

    /**
     * 按用户名更新配置（不存在则插入，存在则更新）
     * （MyBatis的UPSERT语法，兼容MySQL）
     * @param sysUserConfig 配置信息
     * @return 影响行数
     */
    int upsertByUsername(SysUserConfig sysUserConfig);
}