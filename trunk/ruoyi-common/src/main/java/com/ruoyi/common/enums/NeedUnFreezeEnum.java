package com.ruoyi.common.enums;

/**
 * 冻结枚举
 */
public enum NeedUnFreezeEnum {

    NOT_NEED(0, "不需要解冻"),
    NEED(1, "需要解冻");

    private Integer code;

    private String name;

    NeedUnFreezeEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public int original() {
        return this.code;
    }

    public static NeedUnFreezeEnum convert(Integer code) {
        if (code != null) {
            for (NeedUnFreezeEnum type : values()) {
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
