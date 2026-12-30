package com.ruoyi.erp.common.enums;

public enum RfidPrintStatusEnum {
    NO_PRINTED(-1, "未打印"),
    PRINTING(0, "打印中"),
    PRINTING_SUCCEEDED(1, "打印成功"),
    PRINTING_FAILED(2, "打印失败");
    private final Integer code;
    private final String info;

    RfidPrintStatusEnum(Integer code, String info) {
        this.code = code;
        this.info = info;
    }

    public static RfidPrintStatusEnum convert(Integer code) {
        for (RfidPrintStatusEnum obj : values()) {
            if (obj.code == code.intValue()) {
                return obj;
            }
        }
        return null;
    }

    public Integer getCode() {
        return code;
    }

    public String getInfo() {
        return info;
    }
}
