package com.ruoyi.erp.common.enums;

import lombok.Getter;

@Getter
public enum ErpPurchasePaymentApplyStatusEnums {
    TO_SUBMIT(0, "待提交"),
    PENDING_APPROVAL(1, "待审批"),
    TO_UPLOAD(2, "待上传凭证"),
    TO_REVIEWED(3, "待复核"),
    COMPLETE(4, "完成"),
    REJECTED(5, "拒绝"),
    CANCEL(6, "中止");

    private final Integer code;
    private final String info;

    ErpPurchasePaymentApplyStatusEnums(Integer code, String info) {
        this.code = code;
        this.info = info;
    }
}
