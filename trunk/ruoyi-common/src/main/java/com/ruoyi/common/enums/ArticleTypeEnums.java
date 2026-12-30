package com.ruoyi.common.enums;

public enum ArticleTypeEnums {

    LINK(0, "链接"),
    ARTICLE(1, "文章");

    private Integer code;

    private String name;

    ArticleTypeEnums(Integer code, String name) {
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
