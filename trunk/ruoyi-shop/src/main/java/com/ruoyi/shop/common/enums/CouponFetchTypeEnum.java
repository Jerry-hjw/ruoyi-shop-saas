package com.ruoyi.shop.common.enums;

public enum CouponFetchTypeEnum {

    PASSIVE(0, "后台赠送"),
    INITIATIVE(1, "主动获取");

    private Integer code;
    private String name;

    CouponFetchTypeEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public static CouponFetchTypeEnum convert(Integer code) {
        for (CouponFetchTypeEnum obj : values()) {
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

