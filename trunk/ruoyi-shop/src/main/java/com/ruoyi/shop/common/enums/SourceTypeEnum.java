package com.ruoyi.shop.common.enums;

public enum SourceTypeEnum {

    PC(0, "PC"),
    APP(1, "H5"),
    OFFLINE(2, "线下销售")
    ;

    private Integer code;
    private String name;

    SourceTypeEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public static SourceTypeEnum convert(Integer code) {
        for (SourceTypeEnum obj : values()) {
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

