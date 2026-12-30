package com.ruoyi.shop.common.enums;

public enum UpdateTypeEnum {
    UPDATE_TYPE_NOT_UPDATE(0, "不需要更新"),
    UPDATE_TYPE_HAS_UPDATE(1, "可选更新"),
    UPDATE_TYPE_MUST_UPDATE(2, "必需更新");

    private Integer code;
    private String name;

    UpdateTypeEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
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
