package com.ruoyi.erp.common.enums;

/**
 * 提货单状态枚举
 */
public enum TakeDeliveryStatusEnums {
    TO_WRITTEN_OFF(0, "待核销"),
    WRITTEN_OFF(1, "已核销"),
    CANCELLED(2, "已取消");


    private Integer code;

    private String name;

    TakeDeliveryStatusEnums(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public static TakeDeliveryStatusEnums convert(Integer code) {
        for (TakeDeliveryStatusEnums obj : values()) {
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
