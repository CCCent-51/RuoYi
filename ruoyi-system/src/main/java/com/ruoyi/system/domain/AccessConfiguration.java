package com.ruoyi.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("access_configuration")
public class AccessConfiguration {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id; // 改为bigint对应Long类型
    private String configName;
    private String domainName;
    private String officeWebAddress;
    private Integer checkIpType;
    private Integer openIpregistry;
    private Integer status;
    private String createBy;
    private Date createTime;
    private String updateBy;
    private Date updateTime;
}