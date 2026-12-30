package com.ruoyi.erp.common.enums;

public enum SourceTypeEnums {

    //
    stockIn(1, "入仓单"),
    stockOut(2, "出仓单"),
    stockTransfer(3, "调拔单"),
    stockAdjust(4, "调节单"),
    stockConstitute(5, "组装单"),
    stockDestuffing(6, "拆装单"),
    seckillActivityApproved(7, "秒杀活动审核"),
    activityApproved(8, "精选活动审核"),
    seckillActivityBacked(9, "秒杀活动回退"),
    activityBacked(10, "精选活动回退"),
    orderPayment(11, "订单支付"),
    cancelOrder(12, "取消订单回退"),
    seckillActivityOffShelf(13, "秒杀活动下架"),
    activityOffShelf(14, "精选活动下架"),
    pickUpOutOfWarehouse(15, "提货出仓"),
    b2bOrder(16, "内部销售"),
    ADD_SALES_INVENTORY(17, "增加销售库存"),
    REDUCE_SALES_INVENTORY(18, "减少销售库存"),
    bondedOut(19, "保税仓出仓"),
    COMPOSITE_DISASSEMBLE_WAITING_APPROVE(20, "复合商品拆装单待审批"),
    COMPOSITE_DISASSEMBLE_DELETED(21, "复合商品拆装单删除"),
    COMPOSITE_DISASSEMBLE_REJECTED(22, "复合商品拆装单拒绝"),
    COMPOSITE_DISASSEMBLE_APPROVE(23, "复合商品拆装单通过"),
    FREEZE_REPLACE(24, "冻结替换");

    private Integer code;
    private String info;

    SourceTypeEnums(Integer code, String info) {
        this.code = code;
        this.info = info;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getInfo() {
        return info;
    }

    public void setInfo(String info) {
        this.info = info;
    }

}
