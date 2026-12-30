package com.ruoyi.common.enums;

public enum ArticleStatusEnums {

    // 已关闭
    OFF(0, "下架"),
    ON(1, "发布");

    private Integer code;

    private String name;

    ArticleStatusEnums(Integer code, String name) {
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
