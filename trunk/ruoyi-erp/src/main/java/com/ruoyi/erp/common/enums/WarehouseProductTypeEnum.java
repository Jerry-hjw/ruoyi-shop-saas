package com.ruoyi.erp.common.enums;

/**
 * map to table: erp_stock_out.stock_out_type
 *
 * @author iven.zheng
 */
public enum WarehouseProductTypeEnum {

    //
    COMMON(0, "普通商品"),
    ACTIVITY(1, "精选活动商品"),
    SECKILL(2, "秒杀商品"),
    COMBIN(3, "套装组装商品"),
    ;

    private Integer code;
    private String name;

    WarehouseProductTypeEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public static WarehouseProductTypeEnum convert(Integer code) {
        for (WarehouseProductTypeEnum obj : values()) {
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
