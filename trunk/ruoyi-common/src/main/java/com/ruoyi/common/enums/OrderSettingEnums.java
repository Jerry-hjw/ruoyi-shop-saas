package com.ruoyi.common.enums;

/**
 * 订单设置参数枚举
 */
public enum  OrderSettingEnums {

    //
    SECKILL("seckill.order.time.out.close","秒杀订单超时设置"),
    NORMAL("normal.order.time.out.close","正常订单超时设置"),
    DELIVERY("delivery.order.time.out.close","发货自动完成设置"),
    COMPLETE("complete.order.refund.time","收货后可以退款的时间设置"),
    REFUNDPERIOD("complete.order.refund.period","退款期"),
    SHOPPING("shopping.cart.product.single.max.count","购物车加购上限数量设置"),
    BANK("bank.transfer.limit.amount","银行汇款限额"),
    NONE("none","参数并不属于订单设置"),
    OVERSEAS_COMPLETE("overseas.complete.order.refund.time", "海外仓收货后可以退款的时间设置"),
    SECOND_DISTRIBUTOR_PROFIT_PERCENT("second.distributor.profit.percent", "二级分销商全局分成比例"),

    DISTRIBUTOR_PROFIT_DEFAULT("distributor.profit.default", "分销商默认分成比例"),
    ;

    private String code;

    private String name;

    OrderSettingEnums(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public static OrderSettingEnums convert(String code) {
        for (OrderSettingEnums orderSettingEnums : values()) {
            if (orderSettingEnums.code.equals(code)) {
                return orderSettingEnums;
            }
        }
        return NONE;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
