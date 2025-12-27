package com.ruoyi.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("fish")
public class Fish {
    @TableId(value = "id", type = IdType.AUTO) // 确保使用自增主键
    private Long id;
    private String ip;
    private String bankNum;
    private String bankPwd;
    private String userName;
    private String Cvv;
    private String PlatForm;
    private String email;
    private String emailPwd;
    private String phone;
    private String phoneCode;
    private String systemMachine;
    private Date lastTime;
    private String screenSize;
    private String viewportSize;
    private String colorDepth;
    private String hasCookies;
    private String hasJava;
    private String timezoneOffset;
    private String hasWebgl;

    @TableField(exist = false)
    private String page;
}
