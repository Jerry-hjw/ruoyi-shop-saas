package com.ruoyi.erp.common.enums;

public enum ErpB2bOrderStatusEnum {
    CREATED(0, "已创建"),
    APPROVD(1, "已审批"),
    REJECTED(2, "已拒绝"),
    CONFIRM(3, "已确认"),
    COMPLETED(4, "已完成"),
    CANCELED(5, "已取消"),
    ;

    private final Integer code;
    private final String info;

    ErpB2bOrderStatusEnum(Integer code, String info) {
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
