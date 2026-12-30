package com.ruoyi.shop.common.enums;

/**
 * 推销员状态
 */
public enum PromoterStatusEnum {

    /** "帐号状态:0->未认证；1->已认证(正常状态);2->禁用状态")*/
    PENDING(0, "未认证"),
    APPROVED(1, "已认证(正常状态)"),
    DISABLED(2, "禁用");

    private Integer code;
    private String name;

    PromoterStatusEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public static PromoterStatusEnum convert(Integer code) {
        for (PromoterStatusEnum obj : values()) {
            if (obj.code.equals(code))
                return obj;
        }
        return PENDING;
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
