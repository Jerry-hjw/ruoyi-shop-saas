package com.ruoyi.shop.common.enums;

/**
 * 退货类型
 */
public enum RefundTypeEnum {
    RETURN_ALL(0, "全部退货"),
    RETURN_PARTIAL(1, "部分退货");

    private Integer code;
    private String name;

    RefundTypeEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public static RefundTypeEnum convert(int code) {
        for (RefundTypeEnum obj : values()) {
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
