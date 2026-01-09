package com.ruoyi.system.domain;

import lombok.Data;
import java.util.Date;

@Data
public class VcodeTemplate {
    private Integer id;
    private String templateName;
    private String buttonText;
    private String title;
    private String description;
    private String input1Title;
    private String input2Title;
    private String input3Title;
    private String birthdayTitle;
    private String submitText;
    private String errorMessage;
    private Date createTime;
    private Date updateTime;
}