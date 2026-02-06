package com.ruoyi.system.business.mapper;

import com.ruoyi.system.business.domain.BizCustomer1;

import java.util.List;

/**
 * 用户表 数据层
 * 
 * @author ruoyi
 */
public interface BizCustomerMapper1
{
    /**
     * 根据条件分页查询用户列表
     * 
     * @param customer 用户信息
     * @return 用户信息集合信息
     */
    public List<BizCustomer1> selectCustomerList(BizCustomer1 customer);

    public int insertCustomer(BizCustomer1 customer);

}
