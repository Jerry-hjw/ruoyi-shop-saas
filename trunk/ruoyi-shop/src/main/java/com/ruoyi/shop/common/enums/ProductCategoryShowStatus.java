package com.ruoyi.shop.common.enums;

/**
 * 商品分类展示状态
 *
 * @author ruoyi
 */
public enum ProductCategoryShowStatus {

    NOT_SHOW(0, "不展示"),
    SHOW(1, "展示");

    private final Integer code;
    private final String info;

    ProductCategoryShowStatus(Integer code, String info) {
        this.code = code;
        this.info = info;
    }

    public static String getInfo(Integer code) {
        for (ProductCategoryShowStatus productAttributeCateType : values()) {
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
