package com.ruoyi.erp.common.enums;

public enum ErpPurchaseOrderPayStatusEnum {

    //
    WAITING_TO_PAY(0, "未付款"),
    PAYING(1, "付款中"),
    COMPLETE(2, "付款完成");

    private final Integer code;
    private final String info;

    ErpPurchaseOrderPayStatusEnum(int code, String info) {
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
