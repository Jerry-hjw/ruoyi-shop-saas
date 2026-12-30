package com.ruoyi.model.enums;

/**
 * 首頁海報枚舉
 *
 * @author haojun.wu
 */
public enum HomePagePosterStatusEnum {

    PUT_ON("0", "發佈"),
    PUT_OFF("1", "下架");

    private String code;
    private String name;

    HomePagePosterStatusEnum(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public static HomePagePosterStatusEnum convert(String code) {
        for (HomePagePosterStatusEnum obj : values()) {
            if (obj.code.equals(code)) {
                return obj;
            }
        }
        return null;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

}
