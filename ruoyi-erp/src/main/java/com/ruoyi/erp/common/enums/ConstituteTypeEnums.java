package com.ruoyi.erp.common.enums;

public enum ConstituteTypeEnums {
    ASSEMBLE(1, "组装"),
    RESOLUTION(2, "拆装");

    private final Integer code;
    private final String info;

    ConstituteTypeEnums(Integer code, String info) {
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
