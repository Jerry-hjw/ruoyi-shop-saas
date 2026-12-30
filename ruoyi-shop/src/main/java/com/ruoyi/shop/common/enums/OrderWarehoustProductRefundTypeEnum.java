package com.ruoyi.shop.common.enums;

/**
 * 退货类型
 */
public enum OrderWarehoustProductRefundTypeEnum {
    N(0, "否"),
    Y(1, "是");

    private Integer code;
    private String name;

    OrderWarehoustProductRefundTypeEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public static OrderWarehoustProductRefundTypeEnum convert(int code) {
        for (OrderWarehoustProductRefundTypeEnum obj : values()) {
            if (obj.code == code)
                return obj;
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
