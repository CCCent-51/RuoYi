package com.ruoyi.system.business.domain;

import com.ruoyi.common.core.domain.BaseEntity;
import lombok.Data;

/**
 * 用户对象 sys_user
 * 
 * @author ruoyi
 */
@Data
public class BizCustomer1 extends BaseEntity
{
    /** 客户ID */
    private Long customerId;
    /** 客户名称 */
    private String customerName;
    /** 联系人 */
    private String contactName;
    /** 联系电话 */
    private String contactPhone;
    /** 所属部门 */
    private Long deptId;
}
