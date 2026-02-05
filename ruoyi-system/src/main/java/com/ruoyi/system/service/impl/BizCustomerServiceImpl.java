package com.ruoyi.system.service.impl;

import java.util.List;

import com.ruoyi.common.annotation.DataScope;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.mapper.BizCustomerMapper;
import com.ruoyi.system.domain.BizCustomer;
import com.ruoyi.system.service.IBizCustomerService;

/**
 * 客户Service业务层处理
 * 
 * @author ruoyi
 * @date 2026-02-04
 */
@Service
public class BizCustomerServiceImpl implements IBizCustomerService 
{
    @Autowired
    private BizCustomerMapper bizCustomerMapper;

    /**
     * 查询客户
     * 
     * @param customerId 客户主键
     * @return 客户
     */
    @Override
    public BizCustomer selectBizCustomerByCustomerId(Long customerId)
    {
        return bizCustomerMapper.selectBizCustomerByCustomerId(customerId);
    }

    /**
     * 查询客户列表
     * 
     * @param bizCustomer 客户
     * @return 客户
     */
    @Override
    public List<BizCustomer> selectBizCustomerList(BizCustomer bizCustomer)
    {
        return bizCustomerMapper.selectBizCustomerList(bizCustomer);
    }

    /**
     * 查询客户列表
     *
     * @param bizCustomer 客户
     * @return 客户
     */
    @DataScope(deptAlias = "c", userAlias = "c", userColumn = "create_by")
    @Override
    public List<BizCustomer> selectBizCustomerMyList(BizCustomer bizCustomer)
    {
        return bizCustomerMapper.selectBizCustomerList(bizCustomer);
    }

    /**
     * 新增客户
     * 
     * @param bizCustomer 客户
     * @return 结果
     */
    @Override
    public int insertBizCustomer(BizCustomer bizCustomer)
    {
        // 调用通用校验
        if (!checkCustomerNameUnique(bizCustomer)) {
            throw new ServiceException("新增客户'" + bizCustomer.getCustomerName() + "'失败，名称已存在");
        }
        bizCustomer.setCreateTime(DateUtils.getNowDate());
        return bizCustomerMapper.insertBizCustomer(bizCustomer);
    }

    /**
     * 修改客户
     * 
     * @param bizCustomer 客户
     * @return 结果
     */
    @Override
    public int updateBizCustomer(BizCustomer bizCustomer)
    {
        // 调用通用校验
        if (!checkCustomerNameUnique(bizCustomer)) {
            throw new ServiceException("修改客户'" + bizCustomer.getCustomerName() + "'失败，名称已存在");
        }
        bizCustomer.setUpdateTime(DateUtils.getNowDate());
        return bizCustomerMapper.updateBizCustomer(bizCustomer);
    }

    /**
     * 批量删除客户
     * 
     * @param customerIds 需要删除的客户主键
     * @return 结果
     */
    @Override
    public int deleteBizCustomerByCustomerIds(Long[] customerIds)
    {
        return bizCustomerMapper.deleteBizCustomerByCustomerIds(customerIds);
    }

    /**
     * 删除客户信息
     * 
     * @param customerId 客户主键
     * @return 结果
     */
    @Override
    public int deleteBizCustomerByCustomerId(Long customerId)
    {
        return bizCustomerMapper.deleteBizCustomerByCustomerId(customerId);
    }

    /**
     * 校验客户名称是否唯一
     */
    public boolean checkCustomerNameUnique(BizCustomer customer) {
        Long customerId = customer.getCustomerId() == null ? -1L : customer.getCustomerId();
        BizCustomer info = bizCustomerMapper.checkCustomerNameUnique(customer.getCustomerName());

        // 如果找到了同名的记录，且该记录的 ID 与当前正在修改的 ID 不同，说明冲突了
        if (StringUtils.isNotNull(info) && !info.getCustomerId().equals(customerId)) {
            return false; // 不唯一
        }
        return true; // 唯一
    }
}
