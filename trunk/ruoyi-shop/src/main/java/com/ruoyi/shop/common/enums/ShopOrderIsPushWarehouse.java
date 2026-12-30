package com.ruoyi.shop.common.enums;

/**
 *  订单是否已推单到仓库
 *
 * @author zhengyu
 */
public enum ShopOrderIsPushWarehouse
{
    COMMON(0, "未推送"),
    SUCCESS(1, "已推送"),
    FAIL(2, "推送失败");

    private final Integer code;
    private final String info;

    ShopOrderIsPushWarehouse(Integer code, String info)
    {
        this.code = code;
        this.info = info;
    }

    public static String getInfo(Integer code) {
        for (ShopOrderIsPushWarehouse productType : values()) {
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
