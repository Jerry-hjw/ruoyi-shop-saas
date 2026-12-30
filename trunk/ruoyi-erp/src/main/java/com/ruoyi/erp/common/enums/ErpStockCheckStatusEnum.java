package com.ruoyi.erp.common.enums;

/**
 * 盘点单状态
 *
 * @author haojun.wu
 */

public enum ErpStockCheckStatusEnum {
    //
    CREATED(0, "已创建"),
    CHECKING(1, "盘点中"),
    REJECTED(2, "已经拒绝"),
    COMPLETED(3, "已完成"),
    WAITING_JUDGE(4, "待审核");

    private final int code;
    private final String info;

    ErpStockCheckStatusEnum(Integer code, String info) {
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
