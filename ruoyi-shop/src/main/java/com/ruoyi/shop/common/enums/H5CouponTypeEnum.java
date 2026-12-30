package com.ruoyi.shop.common.enums;

public enum H5CouponTypeEnum {

    SHIPPING_LIMIT(-1, "运费券"),
    NO_LIMIT(0, "通用券"),
    CATEGORY_LIMIT(1, "限类券"),
    PRODUCT_LIMIT(2, "商品券"),
    BRAND_LIMIT(3, "品牌券")
    ;

    private Integer code;
    private String name;

    H5CouponTypeEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public static H5CouponTypeEnum convert(Integer code) {
        for (H5CouponTypeEnum obj : values()) {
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

