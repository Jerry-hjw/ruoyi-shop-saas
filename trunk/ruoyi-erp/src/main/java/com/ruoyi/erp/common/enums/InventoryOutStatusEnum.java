package com.ruoyi.erp.common.enums;

public enum InventoryOutStatusEnum {
    NOT_OUT_OF_STOCK(0, "未出仓"),
    OUTING_OF_STOCK(1, "出仓中"),
    OUT_OF_STOCK(2, "已出仓"),
    REFUND_OF_STOCK(3, "已退仓");
    private Integer code;
    private String name;

    InventoryOutStatusEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public static InventoryOutStatusEnum convert(Integer code) {
        for (InventoryOutStatusEnum obj : values()) {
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
