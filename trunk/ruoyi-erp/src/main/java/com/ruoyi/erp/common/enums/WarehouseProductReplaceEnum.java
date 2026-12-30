package com.ruoyi.erp.common.enums;


public enum WarehouseProductReplaceEnum {

    YES_REPLACE(0, "允许替换"),
    NO_REPLACE(1, "不允许替换");

    private final int code;
    private final String info;


    WarehouseProductReplaceEnum(int code, String info) {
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
