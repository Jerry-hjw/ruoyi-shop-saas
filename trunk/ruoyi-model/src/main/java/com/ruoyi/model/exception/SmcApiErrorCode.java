package com.ruoyi.model.exception;

public enum SmcApiErrorCode {

    // 检查身份 ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    CODE_0001("0001", "会员身份信息无效，请联系管理员"),

    // 活动~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    CODE_2001("2001", "活动不存在"),
    CODE_2002("2002", "活动已结束"),
    CODE_2003("2003", "活动未开始"),
    CODE_2004("2004", "活动已停用"),
    CODE_2005("2005", "活动审核未通过"),

    // 商品~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    CODE_3001("3001", "商品不存在"),

    ;

    private String code;
    private String message;

    private SmcApiErrorCode(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public static SmcApiErrorCode convert(String code) {
        for (SmcApiErrorCode s : values()) {
            if (s.getCode().equals(code)) {
                return s;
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

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

}
