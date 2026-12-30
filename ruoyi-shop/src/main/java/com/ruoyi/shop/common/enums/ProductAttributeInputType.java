package com.ruoyi.shop.common.enums;

/**
 * 属性录入方式：0->手工录入；1->从列表中选取
 *
 * @author ruoyi
 */
public enum ProductAttributeInputType {

    //
    MANUAL_INPUT(0, "手工录入"),
    SELECT_FROM_LIST(1, "从列表中选取");

    private final Integer code;
    private final String info;

    ProductAttributeInputType(Integer code, String info) {
        this.code = code;
        this.info = info;
    }

    public static String getInfo(Integer code) {
        for (ProductAttributeInputType productAttributeCateType : values()) {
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
