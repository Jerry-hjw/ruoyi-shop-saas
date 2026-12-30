package com.ruoyi.erp.common.enums;

public enum ErpB2BOrderStockInStatusEnum {
    STOCK_IN_NO(0, "未创建"),
    STOCK_IN_YES(1, "已创建"),
    STOCK_IN_COMPLETE(2, "已完成");

    private final Integer code;
    private final String info;

    ErpB2BOrderStockInStatusEnum(Integer code, String info) {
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
