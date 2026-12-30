package com.ruoyi.erp.common.enums;

/**
 * 供应商月清算状态
 *
 * @author haojun.wu
 */

public enum ErpSupplierMonthlySettleStatusEnum {
    //
    WAITING_APPROVE(0, "待审批"),
    SUCCESS(1, "已完成"),
    REJECTED(2, "已拒绝"),
    WAITING_UPLOAD(3, "等待上传凭证"),
    ;

    private final int code;
    private final String info;

    ErpSupplierMonthlySettleStatusEnum(Integer code, String info) {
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
