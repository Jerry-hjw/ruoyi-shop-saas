package com.ruoyi.erp.common.enums;

/**
 * @author ruoyi
 */
public enum RfidStatusLogOperateTypeEnum {
    SALE(0, "销售"),
    ASSEMBLY_OR_DISASSEMBLY(1, "组装或拆装"),
    STOCK_IN(2, "进仓"),
    STOCK_OUT(3, "出仓"),
    ADJUST(4, "调节"),
    TRANSFER(5, "调拨"),
    ACTIVITY(6, "精选活动"),
    SECKILL(7, "秒杀活动"),
    FREEZE_REPLACE(8, "后台冻结替换"),
    SALE_REPLACE(9, "销售替换"),
    STOCK_OUT_REPLACE(10, "出仓替换"),
    B2B(11, "内部销售"),
    CHECK(12, "盘点"),
    ADD_SALES_INVENTORY(13, "增加销售库存"),
    REDUCE_SALES_INVENTORY(14, "减少销售库存"),
    COMPOSITE_PRODUCT_DISASSEMBLY(15, "复合商品拆装"),
    UPDATE_SUB_WAREHOUSE(16, "修改子仓库");

    private int code;
    private String name;

    RfidStatusLogOperateTypeEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public static RfidStatusLogOperateTypeEnum convert(Integer code) {
        for (RfidStatusLogOperateTypeEnum obj : values()) {
            if (obj.code == code) {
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
