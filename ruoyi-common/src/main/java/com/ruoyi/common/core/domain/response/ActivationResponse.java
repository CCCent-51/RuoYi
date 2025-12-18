package com.ruoyi.common.core.domain.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ActivationResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 激活截止日期 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date activationExpiryDate;

    /** 授权时长（天） */
    private Integer durationDays;

    /** 实际激活日期 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date activationDate;

    /** Token T 的失效日期 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date tokenExpiryDate;

    /** 备注 */
    private String remark;

    /** 总下载配额 */
    private Integer maxDownloads;

    /** 剩余下载次数 */
    private Integer remainingDownloads;

}
