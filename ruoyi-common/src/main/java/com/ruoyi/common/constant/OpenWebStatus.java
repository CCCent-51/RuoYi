package com.ruoyi.common.constant;

import com.ruoyi.common.core.domain.R;

/**
 * 开放接口的返回状态码
 */
public enum OpenWebStatus {
    SUCCESS(200, "成功"),
    ERROR(500, "系统错误");


    // 失败状态码
    private int code;
    // 失败状态码对应的错误信息
    private String message;

    OpenWebStatus(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }


    public static OpenWebStatus getByCode(int code) {
        for (OpenWebStatus status : OpenWebStatus.values()) {
            if (status.getCode() == code) {
                return status;
            }
        }
        return null;
    }

    // 返回失败信息
    public R<Void> buildFail() {
        return R.fail(this.code, this.message);
    }


    // 返回成功信息
    public <T> R<T> buildSuccess(T data) {
        return R.ok(this.message, this.code, data);
        
    }
}
