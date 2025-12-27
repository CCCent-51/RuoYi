package com.ruoyi.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("access_configuration")
public class AccessConfiguration {

    @TableId(value = "id", type = IdType.AUTO)
    private int Id;
    private String name;
    private String domainName;
    private String officeWebAddress;
    private String countriesWhitelist;
    private String countriesBlacklist;
    private String interceptClient;
    private String interceptSendWeb;
    private String checkIpType;
    private String openIpregistry;
}
