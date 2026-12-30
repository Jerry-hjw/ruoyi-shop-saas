package com.ruoyi.erp.common.enums;

public enum StockTransferStatusEnum {
    CERATE(0, "创建"),
    APPROVED(1, "已审批"),
    REJECTED(2, "已拒绝"),
    COMPLETED(3, "已完成"),
    CANCELLED(4, "已取消");
    private final int code;
    private final String info;

    StockTransferStatusEnum(Integer code, String info) {
        this.code = code;
        this.info = info;
    }

    public static StockTransferStatusEnum convert(Integer code) {
        for (StockTransferStatusEnum obj : values()) {
            if (obj.code == code) {
                return obj;
            }
        }
        return null;
    }

    public Integer getCode() {
        return code;
    }

    public String getInfo() {
        return info;
    }
}
