package com.ruoyi.erp.common.enums;

import lombok.Getter;

@Getter
public enum ErpPurchasePaymentPlanStatusEnums {

    WAITING_TO_APPROVE(0, "待付款"),
    PAYING(1, "付款中"),
    COMPLETE(2, "付款完成");

    private final Integer code;
    private final String info;

    ErpPurchasePaymentPlanStatusEnums(Integer code, String info) {
        this.code = code;
        this.info = info;
    }
}
