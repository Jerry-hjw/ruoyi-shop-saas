package com.ruoyi.erp.common.enums;

public enum ErpUnitEnum {
    ITEM(0, "件"),
    BOTTLE(4, "瓶"),
    BARREL(5, "桶"),
    BOX(6, "箱"),
    WUN(7, "只"),
    PIECE(8, "个");

    private Integer code;
    private String name;

    ErpUnitEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public static ErpUnitEnum convert(Integer code) {
        for (ErpUnitEnum obj : values()) {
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
