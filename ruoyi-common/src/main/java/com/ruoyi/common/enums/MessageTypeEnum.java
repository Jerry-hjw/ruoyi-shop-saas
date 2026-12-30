package com.ruoyi.common.enums;

/**
 * 通知类型枚举
 *
 */
public enum MessageTypeEnum {

    PRODUCT_ADD(1, "商品上架"),
    HIGH_COMMISSION_PRODUCT_ADD(2, "新增高佣产品"),
    MEMBER_ADD(3, "新增拓展会员"),
    ORDER_PAYMENT(4, "支付订单"),
    ORDER_COMPLETE(5, "完成订单"),
    WITHDRAWAL_COMPLETE(6, "提现完成"),
    WITHDRAWAL_REFUSE(7, "提现被拒绝");

    private Integer code;

    private String name;

    MessageTypeEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    /**
     * 如果传入的 code 为空, 则默认为商户账户
     *
     * @param code code
     * @return AccountTypeEnum
     */
    public static MessageTypeEnum convert(Integer code) {
        for (MessageTypeEnum typeEnum : values()) {
            if (typeEnum.code.equals(code)) {
                return typeEnum;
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
