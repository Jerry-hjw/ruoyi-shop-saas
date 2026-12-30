package com.ruoyi.shop.common.enums;

/**
 * 用户状态
 * 
 * @author ruoyi
 */
public enum ProductAttributeCateType
{
    ATTRIBUTE(0, "属性"),
    PARAM(1, "参数");

    private final Integer code;
    private final String info;

    ProductAttributeCateType(Integer code, String info)
    {
        this.code = code;
        this.info = info;
    }

    public static String getInfo(Integer code) {
        for (ProductAttributeCateType productAttributeCateType : values()) {
            if (productAttributeCateType.code.equals(code)) {
                return productAttributeCateType.getInfo();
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
