package com.ruoyi.shop.common.enums;

public enum TakeTypeEnum {
    SELF_MENTION(0, "自提"),
    DETTI(1, "代提");
    private Integer code;
    private String name;

    TakeTypeEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public static TakeTypeEnum convert(Integer code) {
        for (TakeTypeEnum obj : values()) {
            if (obj.code.equals(code))
                return obj;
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
