package com.ruoyi.shop.common.enums;

/**
 * 订单状态
 */
public enum OrderSignStatusEnum {
    NOT(0,"未签收"),
    PART(1,"部分签收"),
    FINISH(2,"已签收")
    ;


    private Integer code;
    private String name;

    OrderSignStatusEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public static OrderSignStatusEnum convert(Integer code) {
        for (OrderSignStatusEnum obj : values()) {
            if (obj.code.equals(code))
                return obj;
        }
        return NOT;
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
