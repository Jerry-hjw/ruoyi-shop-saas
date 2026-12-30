package com.ruoyi.common.utils.i18n;
public enum MessageType {
    cpsType("1", "CpsErrorCode.code"), 
    verificationType("0", "VerificationErrorCode.code");
    private String code;
    private String name;

    private MessageType(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public static MessageType convert(String code) {
        for (MessageType notice : values()) {
            if (notice.code.equals(code)) {
                return notice;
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
