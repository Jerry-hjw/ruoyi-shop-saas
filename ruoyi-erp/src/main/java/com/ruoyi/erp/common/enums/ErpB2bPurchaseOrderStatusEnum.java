package com.ruoyi.erp.common.enums;

public enum ErpB2bPurchaseOrderStatusEnum {
    CREATED(0, "已创建"),
    CONFIRM(1, "已确认"),
    REJECTED(2, "已确认拒绝"),
    APPROVED(3, "已审批"),
    COMPETED(4, "已完成");
    private final Integer code;
    private final String info;

    ErpB2bPurchaseOrderStatusEnum(int code, String info) {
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

