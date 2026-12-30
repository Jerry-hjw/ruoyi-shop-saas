package com.ruoyi.shop.common.enums;

public enum OfflineDailySettleStatusEnum {

    //
    WAITING_APPROVE(0, "待审批"),
    WAITING_PAY(1, "待收款"),
    SUCCESS(2, "已完成");

    private Integer code;
    private String name;

    OfflineDailySettleStatusEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public static OfflineDailySettleStatusEnum convert(Integer code) {
        for (OfflineDailySettleStatusEnum obj : values()) {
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

