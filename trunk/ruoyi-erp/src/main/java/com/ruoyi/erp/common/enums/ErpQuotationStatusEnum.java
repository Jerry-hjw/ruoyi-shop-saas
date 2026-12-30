package com.ruoyi.erp.common.enums;

public enum ErpQuotationStatusEnum {
    CREATED(0, "已创建"),
    APPROVED(1, "已审批"),
    REFUSE(2, "已拒绝"),
    COMPLETED(3, "已完成"),
    CANCELLED(4, "已取消");

    private final Integer code;
    private final String name;

    public Integer getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    ErpQuotationStatusEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }
}
