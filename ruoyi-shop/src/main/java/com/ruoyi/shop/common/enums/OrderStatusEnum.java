package com.ruoyi.shop.common.enums;

/**
 * 订单状态
 */
public enum OrderStatusEnum {

    // 0=待付款,1=已存仓,2=待提货,3=已收货,4=已取消,5=已完成,6=已退款
    PENDING_PAYMENT(0, "待付款"),
    PAYMENTED(1, "待发货"),
    SHIPPED(2, "已发货"),
    RECEIVED(3, "已收货"),
    CANCEL(4, "已取消"),
    SUCCESS(5, "已完成"),
    REFUNDED_MONEY(6, "已退款");

    private Integer code;
    private String name;

    OrderStatusEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public static OrderStatusEnum convert(Integer code) {
        for (OrderStatusEnum obj : values()) {
            if (obj.code.equals(code))
                return obj;
        }
        return CANCEL;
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
