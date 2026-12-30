package com.ruoyi.shop.common.enums;

public enum BillStatusEnum {

    N(0, "未开票"),
    Y(1, "已开票");

    private Integer code;
    private String name;

    BillStatusEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public static BillStatusEnum convert(Integer code) {
        for (BillStatusEnum obj : values()) {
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

