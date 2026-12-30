package com.ruoyi.model.enums;

/**
 * 街市消息枚舉
 *
 * @author haojun.wu
 */
public enum NewsInfoStatusEnum {

    PUT_ON("0", "發佈"),
    PUT_OFF("1", "下架");

    private String code;
    private String name;

    NewsInfoStatusEnum(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public static NewsInfoStatusEnum convert(String code) {
        for (NewsInfoStatusEnum obj : values()) {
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
