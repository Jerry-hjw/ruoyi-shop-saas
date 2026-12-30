package com.ruoyi.shop.common.enums;

/**
 * 销售点 类型
 *
 * @author ruoyi
 */
public enum SalesPointTypeEnum
{
    OWNED_STORE(1, "直营店"),
    FRANCHISE(2, "加盟店");

    private final Integer code;
    private final String info;

    SalesPointTypeEnum(Integer code, String info)
    {
        this.code = code;
        this.info = info;
    }

    public static String getInfo(Integer code) {
        for (SalesPointTypeEnum typeEnum : values()) {
            if (typeEnum.code.equals(code)) {
                return typeEnum.getInfo();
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
