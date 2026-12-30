package com.ruoyi.erp.common.enums;

public enum StockInTypeEnum {


    PURCHASE(0, "采购"),
    RETURN(1, "退货"),
    OTHER(2, "其他"),
    SELF_WITHDRAWAL(3, "自提退仓"),
    INNER_SALE(4, "内部销售进仓"),
    DISASSEMBLE(5, "复合商品拆装"),
    OFFLINE_SALES_REFUND(6, "线下销售退货");
    private final int code;
    private final String info;

    StockInTypeEnum(int code, String info) {
        this.code = code;
        this.info = info;
    }

    public static StockInTypeEnum convert(Integer code) {
        for (StockInTypeEnum obj : values()) {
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
