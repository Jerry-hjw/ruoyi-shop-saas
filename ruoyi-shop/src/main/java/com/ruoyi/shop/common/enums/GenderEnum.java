package com.ruoyi.shop.common.enums;

/**
 * 用户状态
 * 
 * @author ruoyi
 */
public enum GenderEnum
{
    UNKNOWN(0, "未知"),
    MAN(1, "男"),
    WOMAN(2, "女");

    private final Integer code;
    private final String info;

    GenderEnum(Integer code, String info)
    {
        this.code = code;
        this.info = info;
    }

    public static String getInfo(Integer code) {
        for (GenderEnum couponType : values()) {
            if (couponType.code.equals(code)) {
                return couponType.getInfo();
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
