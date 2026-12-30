package com.ruoyi.erp.common.enums;

public enum ErpPurchaseOrderTypeEnum {
    PURCHASE(0, "普通采购单"),
    B2B_PURCHASE(1, "内部采购单"),
    ;
    private final Integer code;
    private final String info;

    ErpPurchaseOrderTypeEnum(int code, String info) {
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
