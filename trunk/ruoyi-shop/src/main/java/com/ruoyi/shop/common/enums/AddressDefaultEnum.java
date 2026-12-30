package com.ruoyi.shop.common.enums;

/**
 * 用户状态
 *
 * @author ruoyi
 */
public enum AddressDefaultEnum
{
    FALSE(0, "否"),
    TRUE(1, "是");

    private final Integer code;
    private final String info;

    AddressDefaultEnum(Integer code, String info)
    {
        this.code = code;
        this.info = info;
    }

    public static String getInfo(Integer code) {
        for (AddressDefaultEnum addressDefaultEnum : values()) {
            if (addressDefaultEnum.code.equals(code)) {
                return addressDefaultEnum.getInfo();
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
