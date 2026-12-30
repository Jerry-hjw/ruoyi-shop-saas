package com.ruoyi.shop.common.enums;

public enum SaleSettleTypeEnum {

    OFFLINE(0, "线下订单"),
    CASH(1, "线上到店支付订单")
    ;

    private Integer code;
    private String name;

    SaleSettleTypeEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public static SaleSettleTypeEnum convert(Integer code) {
        for (SaleSettleTypeEnum obj : values()) {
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

