package com.ruoyi.erp.common.enums;

/**
 * 调节单状态
 *
 * @author haojun.wu
 */

public enum ErpStockAdjustStatusEnum {
    //
    CREATED(0, "创建"),
    COMPLETED(1, "已完成"),
    REJECTED(2, "已经拒绝"),
    WAITING_ADJUST(3, "待调节"),
    CANCELLED(4, "已取消");

    private final Integer code;
    private final String info;

    ErpStockAdjustStatusEnum(Integer code, String info) {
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
