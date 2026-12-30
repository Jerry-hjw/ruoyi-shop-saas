package com.ruoyi.model.enums;

public enum FriendLinkStatusEnum {
    ON("0", "正常"),
    OFF("1", "停用");

    private String code;
    private String name;

    FriendLinkStatusEnum(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public static FriendLinkStatusEnum convert(String code) {
        for (FriendLinkStatusEnum obj : values()) {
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
