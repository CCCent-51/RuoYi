package com.ruoyi.system.business.service;

import com.ruoyi.system.business.domain.BizCustomer1;

import java.util.List;

/**
 * 用户 业务层
 * 
 * @author ruoyi
 */
public interface IBizCustomerService1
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
