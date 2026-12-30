package com.ruoyi.erp.common.enums;

public enum CapitalPoolSourceTypeEnums {
    DEPOSIT(1, "资金存入单"),
    WITHDRAWL(2, "资金提现单"),
    TRANSFER(3, "资金转账单"),
    EXCAHNGE(4, "资金换汇单"),
    REMITTANCE(5, "采购汇款单");
    private final Integer code;
    private final String info;

    CapitalPoolSourceTypeEnums(Integer code, String info) {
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
