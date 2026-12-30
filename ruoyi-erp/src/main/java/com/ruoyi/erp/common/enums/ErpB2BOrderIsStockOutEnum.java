package com.ruoyi.erp.common.enums;

public enum ErpB2BOrderIsStockOutEnum {

    STOCK_OUT_NO(0, "未出仓"),
    STOCK_OUT_YES(1, "已出仓");


    private final Integer code;
    private final String info;

    ErpB2BOrderIsStockOutEnum(Integer code, String info) {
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
