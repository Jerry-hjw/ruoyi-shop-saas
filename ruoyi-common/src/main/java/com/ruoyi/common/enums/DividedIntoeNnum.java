package com.ruoyi.common.enums;

/**
 * 邮件状态枚举
 *
 */
public enum DividedIntoeNnum {
    PRIMARY(1, "一级分销"),
    SECONDARY(2, "二级分销"),
    ORDERD_IVIDEDINTO(3, "订单分成"),
    MEMBERPRICE_MINUS_AFFILIATEPRICE(4, "会员价减加盟价");
    ;
    private int code;
    private String name;
    private DividedIntoeNnum(int code, String name) {
        this.code = code;
        this.name = name;
    }

    public static DividedIntoeNnum convert(int code) {
        for (DividedIntoeNnum obj : values()) {
            if (obj.code == code) {
                return obj;
            }
        }
        return null;
    }

    public int getCode() {
        return code;
    }
    public void setCode(int code) {
        this.code = code;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

}
