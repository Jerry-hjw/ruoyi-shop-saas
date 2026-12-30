package com.ruoyi.common.enums;

public enum DeleteStatus {

    DELETED(1, "已刪除"),
    NOT_DELETE(0, "未刪除");

    private final Integer code;
    private final String info;

    DeleteStatus(Integer code, String info) {
        this.code = code;
        this.info = info;
    }

    public Integer getCode() {
        return code;
    }

    public String getInfo() {
        return info;
    }
}
