package com.ruoyi.system.business.service.impl;

import com.ruoyi.common.annotation.DataScope;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.system.business.domain.BizCustomer1;
import com.ruoyi.system.business.mapper.BizCustomerMapper1;
import com.ruoyi.system.business.service.IBizCustomerService1;
import com.ruoyi.system.mapper.*;
import com.ruoyi.system.service.ISysConfigService;
import com.ruoyi.system.service.ISysDeptService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.validation.Validator;
import java.util.List;

/**
 * 用户 业务层处理
 * 
 * @author ruoyi
 */
@Service
public class BizCustomerServiceImpl1 implements IBizCustomerService1
{
    private static final Logger log = LoggerFactory.getLogger(BizCustomerServiceImpl1.class);

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private SysRoleMapper roleMapper;

    @Autowired
    private SysPostMapper postMapper;

    @Autowired
    private SysUserRoleMapper userRoleMapper;

    @Autowired
    private SysUserPostMapper userPostMapper;

    @Autowired
    private ISysConfigService configService;

    @Autowired
    private ISysDeptService deptService;

    @Autowired
    protected Validator validator;

    @Autowired
    protected BizCustomerMapper1 customerMapper;

    /**
     * 根据条件分页查询用户列表
     * 
     * @param  customer 用户信息
     * @return 用户信息集合信息
     */
    @Override
    @DataScope(deptAlias = "c")
    public List<BizCustomer1> selectCustomerList(BizCustomer1 customer) {
        return customerMapper.selectCustomerList(customer);
    }

    @Override
    public int insertCustomer(BizCustomer1 customer) {
        //  获取当前登录用户
        LoginUser loginUser = SecurityUtils.getLoginUser();
        SysUser user = loginUser.getUser();

        //  自动注入归属字段
        customer.setCreateBy(user.getUserName());
        customer.setDeptId(user.getDeptId());
        return customerMapper.insertCustomer(customer);
    }
}
