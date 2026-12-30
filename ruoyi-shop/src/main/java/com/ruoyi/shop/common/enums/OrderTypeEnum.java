package com.ruoyi.shop.common.enums;

public enum OrderTypeEnum {

    COMMON(0, "正常订单"),
    SECKILL(1, "秒杀订单");

    private Integer code;
    private String name;

    OrderTypeEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public static OrderTypeEnum convert(Integer code) {
        for (OrderTypeEnum obj : values()) {
            if (obj.code == code.intValue()) {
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

