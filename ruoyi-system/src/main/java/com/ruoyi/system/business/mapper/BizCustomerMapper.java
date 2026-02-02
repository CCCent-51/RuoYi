package com.ruoyi.system.business.mapper;

import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.system.business.domain.BizCustomer;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * 用户表 数据层
 * 
 * @author ruoyi
 */
public interface BizCustomerMapper
{
    /**
     * 根据条件分页查询用户列表
     * 
     * @param customer 用户信息
     * @return 用户信息集合信息
     */
    public List<BizCustomer> selectCustomerList(BizCustomer customer);

    public int insertCustomer(BizCustomer customer);

}
