package com.ruoyi.shop.common.enums;

/**
 * 用户状态
 * 
 * @author ruoyi
 */
public enum ProductType
{
    SINGPRODUCT(0, "单品"),
    COMBINPRODUCT(1, "套装"),
    COMPOSITEPRODUCT(2, "复合产品");
    private final Integer code;
    private final String info;

    ProductType(Integer code, String info)
    {
        this.code = code;
        this.info = info;
    }

    public static String getInfo(Integer code) {
        for (ProductType productType : values()) {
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
