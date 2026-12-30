package com.ruoyi.shop.common.enums;

/**
 * 订单结算状态
 */
public enum OrderSettlementStatusEnum {

    WAITING_SETTLE(0, "待结算"),
    SETTLED(1, "已结算"),
    NOT_NEED_SETTLE(2, "无需结算"),
    REFUNDED(3, "已退回");

    private Integer code;
    private String name;

    OrderSettlementStatusEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
