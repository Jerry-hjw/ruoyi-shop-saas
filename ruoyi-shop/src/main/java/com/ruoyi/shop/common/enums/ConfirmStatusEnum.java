package com.ruoyi.shop.common.enums;

public enum ConfirmStatusEnum {

    N(0, "未确认"),
    Y(1, "已确认");

    private Integer code;
    private String name;

    ConfirmStatusEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public static ConfirmStatusEnum convert(Integer code) {
        for (ConfirmStatusEnum obj : values()) {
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

