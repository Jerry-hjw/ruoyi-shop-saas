package com.ruoyi.shop.common.enums;

/**
 * 订单状态
 */
public enum CommentStatusEnum {

    N(0, "待评价"),
    Y(1, "已评价");

    private Integer code;
    private String name;

    CommentStatusEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public static CommentStatusEnum convert(Integer code) {
        for (CommentStatusEnum obj : values()) {
            if (obj.code.equals(code)) {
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
