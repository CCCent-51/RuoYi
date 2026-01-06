package com.ruoyi.common.exception.user;

/**
 * 验证码错误异常类
 * 
 * @author ruoyi
 */
public class CaptchaException extends UserException
{
    private static final long serialVersionUID = 1L;

    private String message;

    public CaptchaException()
    {
        super("user.jcaptcha.error", null);
    }

    public CaptchaException(String message)
    {
        super("user.jcaptcha.error", null);
    }

    @Override
    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
