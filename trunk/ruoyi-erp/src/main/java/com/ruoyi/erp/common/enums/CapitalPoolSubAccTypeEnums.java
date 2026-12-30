package com.ruoyi.erp.common.enums;

public enum CapitalPoolSubAccTypeEnums {
    NONE(0, ""),
    AVAILABLE_BALANCE(1, "可用余额"),
    FREEZE_BALANCE(2, "冻结余额");
    private final Integer code;
    private final String info;

    CapitalPoolSubAccTypeEnums(Integer code, String info) {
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
