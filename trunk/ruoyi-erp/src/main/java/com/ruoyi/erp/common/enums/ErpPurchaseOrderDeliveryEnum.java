package com.ruoyi.erp.common.enums;

public enum ErpPurchaseOrderDeliveryEnum {

    CREATED(0, "已创建"),
    APPROVED(1, "已批准"),
    REFUSE(2, "已拒绝"),
    COMPETED(3, "已完成"),
    CANCELLED(4, "已取消");

    private final Integer code;
    private final String info;

    ErpPurchaseOrderDeliveryEnum(Integer code, String info) {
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
