package com.ruoyi.erp.common.enums;

/**
 * 采购单 折扣类型
 * erp_purchase_order.discount_type
 */
public enum DiscountTypeEnum {

    FULL_ORDER(0, "整单折扣"),
    SINGLE_PRODUCT(1, "单品折扣"),
    NO_DISCOUNT(2, "无");
    private final Integer code;
    private final String info;

    public static DiscountTypeEnum convert(Integer code) {
        for (DiscountTypeEnum obj : values()) {
            if (obj.code == code.intValue()) {
                return obj;
            }
        }
        return null;
    }

    DiscountTypeEnum(Integer code, String info) {
        this.code = code;
        this.info = info;
    }

    public Integer getCode() {
        return code;
    }

    public String getInfo() {
        return info;
    }
}
