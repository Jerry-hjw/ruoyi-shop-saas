package com.ruoyi.erp.common.enums;

public enum StockOutStatusEnum {


    CAREATED(0, "已创建"),
    APPROVED(1, "已批准"),
    REFUSE(2, "拒绝"),
    COMPLETED(3, "已完成"),
    CANCELLED(4, "已取消");

    private final int code;
    private final String info;

    StockOutStatusEnum(int code, String info) {
        this.code = code;
        this.info = info;
    }

    public int getCode() {
        return code;
    }

    public String getInfo() {
        return info;
    }
}
