package com.ruoyi.common.enums;

/**
 * 是否退运费
 */
public enum IsReturnFreightEnum {

    FALSE(0, "不退运费"),
    TRUE(1, "退运费");

    private Integer code;

    private String name;

    IsReturnFreightEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public int original() {
        return this.code;
    }

    public static IsReturnFreightEnum convert(Integer code) {
        if (code != null) {
            for (IsReturnFreightEnum type : values()) {
                if (code.equals(type.code)) {
                    return type;
                }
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
