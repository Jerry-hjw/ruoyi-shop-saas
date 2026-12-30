package com.ruoyi.shop.common.exception;

/**
 * 积分异常
 * 
 * @author haojun.wu
 */
public class IntegrationException extends RuntimeException
{
    private static final long serialVersionUID = 1L;

    private Integer code;

    private String message;

    public IntegrationException(String message)
    {
        this.message = message;
    }

    public IntegrationException(String message, Integer code)
    {
        this.message = message;
        this.code = code;
    }

    public IntegrationException(String message, Throwable e)
    {
        super(message, e);
        this.message = message;
    }

    @Override
    public String getMessage()
    {
        return message;
    }

    public Integer getCode()
    {
        return code;
    }
}
