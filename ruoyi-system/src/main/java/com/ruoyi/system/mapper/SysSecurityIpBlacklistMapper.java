package com.ruoyi.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.system.domain.SysSecurityIpBlacklist;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SysSecurityIpBlacklistMapper extends BaseMapper<SysSecurityIpBlacklist> {

    /**
     * 批量插入或更新（针对唯一索引 ip_or_cidr）
     * @param list 实体列表
     * @return 影响行数
     */
    int batchUpsert(@Param("list") List<SysSecurityIpBlacklist> list);

}