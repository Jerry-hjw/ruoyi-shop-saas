package com.ruoyi.shop.common.enums;

public enum H5CouponStatusEnum {

    STOPPED(-1, "已停用"),
    NOT_USE(0, "未使用"),
    USED(1, "已使用"),
    OUT_OF_DATE(2, "已过期");

    private Integer code;
    private String name;

    H5CouponStatusEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public static H5CouponStatusEnum convert(Integer code) {
        for (H5CouponStatusEnum obj : values()) {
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

