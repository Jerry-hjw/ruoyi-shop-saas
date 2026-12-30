package com.ruoyi.shop.common.enums;

/**
 * 是否为可拆装单品
 *
 * @author ruoyi
 */
public enum ProductIsRemovableEnum
{
    N(0, "否"),
    Y(1, "是");

    private final Integer code;
    private final String info;

    ProductIsRemovableEnum(Integer code, String info)
    {
        this.code = code;
        this.info = info;
    }

    public static String getInfo(Integer code) {
        for (ProductIsRemovableEnum productType : values()) {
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
