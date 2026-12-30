package com.ruoyi.shop.common.enums;

public enum AllianceRebateMonthlySettleStatusEnum {

    //
    WAITING_APPROVE(0, "待审批"),
    SUCCESS(1, "已完成"),
    REJECTED(2, "已拒绝");

    private Integer code;
    private String name;

    AllianceRebateMonthlySettleStatusEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public static AllianceRebateMonthlySettleStatusEnum convert(Integer code) {
        for (AllianceRebateMonthlySettleStatusEnum obj : values()) {
            if (obj.code == code.intValue()) {
                return obj;
            }
        }
        return null;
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

