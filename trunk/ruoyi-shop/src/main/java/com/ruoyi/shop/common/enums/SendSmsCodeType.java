package com.ruoyi.shop.common.enums;

/**
 * 用户状态
 *
 * @author ruoyi
 */
public enum SendSmsCodeType
{
    LOGIN(0, "登录"),
    REGISTER(1, "注册"),
    FORGET_PASSWORD(2, "忘记密码"),
    POS(3, "POS机"),
    PROMOTER(4, "添加促销员");

    private final Integer code;
    private final String info;

    SendSmsCodeType(Integer code, String info)
    {
        this.code = code;
        this.info = info;
    }

    public static String getInfo(Integer code) {
        for (SendSmsCodeType productType : values()) {
            if (productType.code.equals(code)) {
                return productType.getInfo();
            }
        }
        return null;
    }

    public Integer getCode()
    {
        return code;
    }

    public String getInfo()
    {
        return info;
    }
}
