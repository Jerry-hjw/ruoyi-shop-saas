package com.ruoyi.model.enums;

public enum BRElectronicCashiterItemsPriceEnum {
    IS_NOT_SELL(0, "未售"),
    IS_SELL(1, "在售");

    private Integer code;
    private String name;

    BRElectronicCashiterItemsPriceEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public static BRElectronicCashiterItemsPriceEnum convert(Integer code) {
        for (BRElectronicCashiterItemsPriceEnum obj : values()) {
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
