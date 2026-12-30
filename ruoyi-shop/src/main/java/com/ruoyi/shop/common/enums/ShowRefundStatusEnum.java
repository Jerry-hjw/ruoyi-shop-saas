package com.ruoyi.shop.common.enums;

/**
 * 退款状态
 */
public enum ShowRefundStatusEnum {

    // 待审批 --> 审核中
    // 待入库 --> 审核通过、商品寄回
    // 待退款 --> 待退款
    // 已完成 --> 审核拒绝、退款成功、退款失败
    REFUND_FAIL(-1, "全部"),
    WAITING_APPROVE(0, "待审批"),
    WAITING_PUT_IN_STORAGE(1, "待入库"),
    WAITING_REFUND(2, "待退款"),
    FINISHED(3, "已完成");

    private int code;
    private String name;

    ShowRefundStatusEnum(int code, String name) {
        this.code = code;
        this.name = name;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
