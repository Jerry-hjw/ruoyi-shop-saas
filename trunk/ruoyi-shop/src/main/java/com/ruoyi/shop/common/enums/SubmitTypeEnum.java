package com.ruoyi.shop.common.enums;

public enum SubmitTypeEnum {

    CART(0, "购物车"),
    BUY_NOW(1, "立即购买");

    private Integer code;
    private String name;

    SubmitTypeEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public static SubmitTypeEnum convert(Integer code) {
        for (SubmitTypeEnum obj : values()) {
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

