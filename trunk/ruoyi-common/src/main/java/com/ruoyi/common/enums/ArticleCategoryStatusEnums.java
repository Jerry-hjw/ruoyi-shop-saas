package com.ruoyi.common.enums;

public enum ArticleCategoryStatusEnums {

    USING(0, "使用"),
    STOPPED(1, "停用");

    private Integer code;

    private String name;

    ArticleCategoryStatusEnums(Integer code, String name) {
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
