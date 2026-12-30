package com.ruoyi.erp.common.enums;

public enum ErpPurchaseOrderIsFinishEnum {
    NO_FINISH(0, "未完成"),
    IS_FINISH(1, "已完成"),
    ;

    ErpPurchaseOrderIsFinishEnum(Integer code, String info) {
        this.code = code;
        this.info = info;
    }

    private final Integer code;
    private final String info;

    public Integer getCode() {
        return code;
    }

    public String getInfo() {
        return info;
    }
}
