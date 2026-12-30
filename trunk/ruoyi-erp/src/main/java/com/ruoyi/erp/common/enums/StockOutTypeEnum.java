package com.ruoyi.erp.common.enums;

/**
 * map to table: erp_stock_out.stock_out_type
 */
public enum StockOutTypeEnum {


    SALE(0, "销售"),
    OTHER(1, "其他"),
    SELF_PICKUP(2, "自提"),
    OFFLINE_SALES(3, "线下销售"),
    INNER_SALES(4, "内部销售");

    private final int code;
    private final String info;

    StockOutTypeEnum(int code, String info) {
        this.code = code;
        this.info = info;
    }

    public static StockOutTypeEnum convert(Integer code) {
        for (StockOutTypeEnum obj : values()) {
            if (obj.code == code) {
                return obj;
            }
        }
        return null;
    }

    public int getCode() {
        return code;
    }

    public String getInfo() {
        return info;
    }
}
