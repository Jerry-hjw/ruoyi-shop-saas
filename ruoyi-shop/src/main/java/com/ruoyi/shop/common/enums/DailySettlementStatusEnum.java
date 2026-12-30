package com.ruoyi.shop.common.enums;

/**
 * 订单日结状态
 */
public enum DailySettlementStatusEnum {
    N(0,"否"),
    Y(1,"是"),
    ;


    private Integer code;
    private String name;

    DailySettlementStatusEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public static DailySettlementStatusEnum convert(Integer code) {
        for (DailySettlementStatusEnum obj : values()) {
            if (obj.code.equals(code))
                return obj;
        }
        return N;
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
