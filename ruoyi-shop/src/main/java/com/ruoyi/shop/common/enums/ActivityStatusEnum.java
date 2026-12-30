package com.ruoyi.shop.common.enums;

public enum ActivityStatusEnum {

    TO_BE_SALES(0,"待销售"),
    UNPAID(1,"待支付"),
    SOLD(2,"已销售"),
    SOLD_OUT(3,"已下架");

    private final Integer code;
    private final String info;


    ActivityStatusEnum(Integer code, String info) {
        this.code = code;
        this.info = info;
    }

    public Integer getCode() {
        return code;
    }

    public String getInfo() {
        return info;
    }
}
