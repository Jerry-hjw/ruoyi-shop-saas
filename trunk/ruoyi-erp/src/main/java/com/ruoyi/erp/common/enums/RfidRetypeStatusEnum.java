package com.ruoyi.erp.common.enums;

public enum RfidRetypeStatusEnum {
    NO(0, "否"),
    YES(1, "是");
    private final Integer code;
    private final String info;

    RfidRetypeStatusEnum(Integer code, String info) {
        this.code = code;
        this.info = info;
    }

    public static RfidRetypeStatusEnum convert(Integer code) {
        for (RfidRetypeStatusEnum obj : values()) {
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
