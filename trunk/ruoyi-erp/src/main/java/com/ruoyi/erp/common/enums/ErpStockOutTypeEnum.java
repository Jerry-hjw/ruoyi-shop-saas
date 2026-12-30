package com.ruoyi.erp.common.enums;

/**
 * map to table: erp_stock_out.stock_out_type
 *
 * @author iven.zheng
 */
public enum ErpStockOutTypeEnum {
    SALE(0, "销售"),
    OTHER(1, "其他"),
    SELF_PICK_UP(2, "自提"),
    ;

    private Integer code;
    private String name;

    ErpStockOutTypeEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public static ErpStockOutTypeEnum convert(Integer code) {
        for (ErpStockOutTypeEnum obj : values()) {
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
