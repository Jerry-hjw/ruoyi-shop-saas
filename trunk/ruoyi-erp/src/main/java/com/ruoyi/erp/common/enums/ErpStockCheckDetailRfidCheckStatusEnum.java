package com.ruoyi.erp.common.enums;

/**
 * 是否已盘点
 *
 * @author haojun.wu
 */

public enum ErpStockCheckDetailRfidCheckStatusEnum {
    //
    UNCHECK(0, "未盘点"),
    CHECKED(1, "已盘点");

    private final Integer code;
    private final String info;

    ErpStockCheckDetailRfidCheckStatusEnum(Integer code, String info) {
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
