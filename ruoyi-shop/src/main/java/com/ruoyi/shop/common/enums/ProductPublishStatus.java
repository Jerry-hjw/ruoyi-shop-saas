package com.ruoyi.shop.common.enums;

/**
 * 商品上架狀態
 *
 * @author ruoyi
 */
public enum ProductPublishStatus {

    OFF_SALE(0, "下架"),
    ON_SALE(1, "上架");

    private final Integer code;
    private final String info;

    ProductPublishStatus(Integer code, String info) {
        this.code = code;
        this.info = info;
    }

    public static String getInfo(Integer code) {
        for (ProductPublishStatus productAttributeCateType : values()) {
            if (productAttributeCateType.code.equals(code)) {
                return productAttributeCateType.getInfo();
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
