package com.ruoyi.shop.common.enums;

public enum CouponStatusEnum {

    STOPPED(0, "停用"),
    OPENING(1, "开启");

    private Integer code;
    private String name;

    CouponStatusEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public static CouponStatusEnum convert(Integer code) {
        for (CouponStatusEnum obj : values()) {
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

