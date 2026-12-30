package com.ruoyi.shop.common.enums;

/**
 * 退款状态
 */
public enum RefundStatusEnum {

    // 待审批 --> 审核中
    // 待入库 --> 审核通过、商品寄回
    // 待退款 --> 待退款
    // 已完成 --> 审核拒绝、退款成功、退款失败
    REVIEW(0, "审核中"),
    REVIEW_PASS(1, "审核通过"),
    PRODUCT_RETURN(2, "商品寄回"),
    REVIEW_REJECT(3, "审核拒绝"),
    REFUND_FAIL(4, "退款失败"),
    REFUND_SUCCESS(5, "退款成功"),
    PENDING_REFUND(6, "待退款");
    private int code;
    private String name;

    RefundStatusEnum(int code, String name) {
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

    public static RefundStatusEnum getByValue(int value) {
        for (RefundStatusEnum Status : values()) {
            if (Status.getCode() == value) {
                return Status;
            }
        }
        return null;
    }
}
