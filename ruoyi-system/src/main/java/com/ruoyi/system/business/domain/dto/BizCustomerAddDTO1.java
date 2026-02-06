package com.ruoyi.system.business.domain.dto;

import lombok.Data;

@Data
public class BizCustomerAddDTO1 {

    /** 客户名称 */
    private String customerName;
    /** 联系人 */
    private String contactName;
    /** 联系电话 */
    private String contactPhone;
    /** 所属部门 */
    private Long deptId;
}
