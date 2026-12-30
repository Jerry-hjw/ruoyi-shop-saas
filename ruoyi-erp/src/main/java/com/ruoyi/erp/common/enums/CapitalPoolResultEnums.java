package com.ruoyi.erp.common.enums;

public enum CapitalPoolResultEnums {
    SUCCESS(1, "成功"),
    BALANCE_NOT_ENOUGH(2, "账户余额不足"),
    FAILED(3, "失败");
    private final Integer code;
    private final String info;

    CapitalPoolResultEnums(Integer code, String info) {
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
