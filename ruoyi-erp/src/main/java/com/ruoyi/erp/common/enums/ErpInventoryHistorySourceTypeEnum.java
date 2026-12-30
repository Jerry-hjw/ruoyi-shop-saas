package com.ruoyi.erp.common.enums;

/**
 * 库存流水原始单类型
 *
 * @author haojun.wu
 */

public enum ErpInventoryHistorySourceTypeEnum {
    //
    STOCK_IN_FORM(1, "进仓单"),
    STOCK_OUT_FORM(2, "出仓单"),
    CHECK_FORM(3, "调拔单"),
    ADJUST_FORM(4, "调节单"),
    ASSEMBLY_FORM(5, "组装单"),
    DISASSEMBLY_FORM(6, "拆装单"),
    SECOND_KILL_JUDGE(7, "限时抢购审核"),
    CHOSEN_JUDGE(8, "精选活动审核"),
    SECOND_KILL_RETURN(9, "限时抢购回退"),
    CHOSEN_RETURN(10, "精选活动回退"),
    PAY_ORDER(11, "订单支付"),
    CANCEL_ORDER_RETURN(12, "取消订单回退"),
    SECOND_KILL_OFF_SALE(13, "限时抢购下架"),
    CHOSEN_OFF_SALE(14, "精选活动下架"),
    TAKE_OUT(15, "提货出仓");

    private final Integer code;
    private final String info;

    ErpInventoryHistorySourceTypeEnum(Integer code, String info) {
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
