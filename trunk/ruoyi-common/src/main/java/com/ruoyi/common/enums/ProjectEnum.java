package com.ruoyi.common.enums;

/**
 * 项目
 */
public enum ProjectEnum {

    //
    TRADE_COLLECTION(0, "交易收款"),
    TRADE_PROFIT(1, "交易分润"),
    TRADE_TAX(2, "交易税费"),
    POSTAGE(3, "运费"),
    UNFREEZE(4, "解冻"),
    WITHDRAW_DEPOSIT(5, "利润提现"),
    FREEZE(6, "冻结"),
    TRADE_GOODS_MONEY(7, "货款"),
    TRADE_TAX_REFUND(8, "税费退回"),
    TRADE_PROFIT_REFUND(9, "分润退回"),
    TRADE_GOODS_MONEY_REFUND(10, "货款退回"),
    POSTAGE_REFUND(11, "运费退回"),
    WITHDRAW_DEPOSIT_BACK(12, "提现退回"),
    INTEGRATION_DEDUCT(13, "积分抵扣"),
    TRADE_COLLECTION_REFUND(14, "交易退回"), // 20210531
    INTEGRATION_DEDUCT_REFUND(15, "积分抵扣退回"), // 20210531

    COUPON_DEDUCT(16, "优惠券抵扣"),
    COUPON_DEDUCT_REFUND(17, "优惠券抵扣退回"),

    MEMBER_DISCOUNT(18, "会员等级抵扣"),
    MEMBER_DISCOUNT_REFUND(19, "会员等级抵扣退回"),

    SHIPPING_COUPON_DEDUCT(20, "运费券抵扣"),
    SHIPPING_COUPON_DEDUCT_REFUND(21, "运费券抵扣退回"),

    ALLIANCE_MONTHLY_SETTLE(22, "加盟商月结清算"),

    CHARGE(23, "交易手续费"),
    CHARGE_REFUND(24, "交易手续费退回"),

    ;

    private Integer code;

    private String name;

    ProjectEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public int original() {
        return this.code;
    }

    /**
     * 如果传入的 code 为空， 则默认为交易收款
     *
     * @param code code
     * @return ProjectEnum
     */
    public static ProjectEnum convert(Integer code) {
        if (code == null) {
            return TRADE_COLLECTION;
        }
        for (ProjectEnum projectEnum : values()) {
            if (projectEnum.code.equals(code)) {
                return projectEnum;
            }
        }
        return TRADE_COLLECTION;
    }

    public Integer getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public void setName(String name) {
        this.name = name;
    }

}

