package com.ruoyi.erp.common.enums;

/**
 * 发货单状态枚举
 */
public enum DeliveryEnums {

    PAYMENTED(7, "待发货"),
    SHIPPED(8, "已发货"),
    RECEIVED(9, "已收货"),
    CANCEL(10, "已取消"),
    SHIPPING(11, "发货中"),
    PICKED(21, "已捡货"),
    PACKING(22, "已打包"),
    LOADING(23, "已发运");

    private Integer code;

    private String name;

    DeliveryEnums(Integer code, String name) {
        this.code = code;
        this.name = name;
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
