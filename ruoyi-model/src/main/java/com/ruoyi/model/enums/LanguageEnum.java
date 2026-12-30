package com.ruoyi.model.enums;

/**
 * 語言枚舉
 *
 * @author haojun.wu
 */
public enum LanguageEnum {

    CHINESE("CN", "中文"),
    ENGLISH("EN", "英文"),
    PORTUGUESE("PT", "葡文");

    private String code;
    private String name;

    LanguageEnum(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public static LanguageEnum convert(String code) {
        for (LanguageEnum obj : values()) {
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
