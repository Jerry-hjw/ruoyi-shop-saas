package com.ruoyi.shop.common.enums;

/**
 * 是否为到店支付（0：否，1：是）
 */
public enum IsPayAtTheStoreEnum {
    N(0,"否"),
    Y(1,"是"),
    ;


    private Integer code;
    private String name;

    IsPayAtTheStoreEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public static IsPayAtTheStoreEnum convert(Integer code) {
        for (IsPayAtTheStoreEnum obj : values()) {
            if (obj.code.equals(code))
                return obj;
        }
        return N;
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
