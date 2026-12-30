package com.ruoyi.shop.common.enums;

/**
 * 提现状态
 *
 * @author ruoyi
 */
public enum WithdrawRecordStatus {

    WAITING_APPROVE(0, "待审核"),
    WAITING_TRANSFER_MONEY(1, "待转账"),
    TRANSFER_MONEY_COMPLETE(2, "已转账"),
    REJECTED(3, "已拒绝"),
    ;

    private final Integer code;
    private final String info;

    WithdrawRecordStatus(Integer code, String info) {
        this.code = code;
        this.info = info;
    }

    public static String getInfo(Integer code) {
        for (WithdrawRecordStatus productAttributeCateType : values()) {
            if (productAttributeCateType.code.equals(code)) {
                return productAttributeCateType.getInfo();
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
