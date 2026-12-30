package com.ruoyi.erp.common.enums;

public enum CapitalPoolItemTypeEnums {
    NONE(0, ""),
    DEPOSIT(1, "资金存入"),
    WITHDRAWL(2, "资金提现"),
    TRANSFER_OUT(3, "资金转账汇出"),
    TRANSFER_IN(4, "资金转账汇入"),
    EXCAHNGE_OUT(5, "资金换汇汇出"),
    EXCAHNGE_IN(6, "资金换汇汇入"),
    REMITTANCE_OUT(7, "采购汇款汇出"),
    REMITTANCE_FEE(8, "汇款手续费"),
    FREEZE(9, "资金冻结"),
    UNFREEZE(10, "资金解冻");
    private final Integer code;
    private final String info;

    CapitalPoolItemTypeEnums(Integer code, String info) {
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
