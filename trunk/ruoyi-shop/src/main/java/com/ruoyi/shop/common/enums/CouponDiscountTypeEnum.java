package com.ruoyi.shop.common.enums;

public enum CouponDiscountTypeEnum {

    FULL_REDUCTION(0, "固定面值满减"),
    FULL_FOLD(1, "满件折"),
    FULL_DISCOUNT(2, "满额折")
    ;

    private Integer code;
    private String name;

    CouponDiscountTypeEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public static CouponDiscountTypeEnum convert(Integer code) {
        for (CouponDiscountTypeEnum obj : values()) {
            if (obj.code == code.intValue()) {
                return obj;
            }
        }
        return null;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}

