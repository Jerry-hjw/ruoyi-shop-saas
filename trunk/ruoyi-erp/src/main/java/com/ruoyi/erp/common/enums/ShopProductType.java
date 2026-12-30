package com.ruoyi.erp.common.enums;

/**
 * 用户状态
 *
 * @author ruoyi
 */
public enum ShopProductType {
    SINGPRODUCT(0, "单品"),
    COMBINPRODUCT(1, "套装");

    private final Integer code;
    private final String info;

    ShopProductType(Integer code, String info) {
        this.code = code;
        this.info = info;
    }

    public static String getInfo(Integer code) {
        for (ShopProductType productType : values()) {
            if (productType.code.equals(code)) {
                return productType.getInfo();
            }
        }
        return null;
    }

    public Integer getCode() {
        return code;
    }

    public String getInfo() {
        return info;
    }
}
