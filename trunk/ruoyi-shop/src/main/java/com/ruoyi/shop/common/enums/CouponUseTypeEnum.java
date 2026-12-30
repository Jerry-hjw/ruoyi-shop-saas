package com.ruoyi.shop.common.enums;

public enum CouponUseTypeEnum {

    ALL(0, "全场通用"),
    SPECIFIC_CATEGORY(1, "指定分类"),
    SPECIFIC_PRODUCT(2, "指定商品"),
    SPECIFIC_BRAND(3, "指定品牌");

    private Integer code;
    private String name;

    CouponUseTypeEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public static CouponUseTypeEnum convert(Integer code) {
        for (CouponUseTypeEnum obj : values()) {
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

