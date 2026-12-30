package com.ruoyi.erp.common.enums;

public enum ShopTakeDeliveryPosTypeEnum {

    WAREHOUSE(1, "仓库"),
    SALES_POINT(2, "销售点");


    private final Integer code;
    private final String info;

    ShopTakeDeliveryPosTypeEnum(Integer code, String info) {
        this.code = code;
        this.info = info;
    }

/*    public static ShopTakeDeliveryPosTypeEnum convert(Integer code) {
        for (ShopTakeDeliveryPosTypeEnum obj : values()) {
            if (obj.code == code.intValue()) {
                return obj;
            }
        }
        return null;
    }*/

    public Integer getCode() {
        return code;
    }

    public String getInfo() {
        return info;
    }
}
