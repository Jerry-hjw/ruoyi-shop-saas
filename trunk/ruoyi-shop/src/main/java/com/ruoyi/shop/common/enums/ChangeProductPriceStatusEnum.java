package com.ruoyi.shop.common.enums;

/**
 * 调价单状态
 */
public enum ChangeProductPriceStatusEnum {

    WAITING_CHECK(0, "待审批"),
    REJECTED(1, "已拒绝"),
    SUCCESS(2, "已完成"),
    ;

    private Integer code;
    private String name;

    ChangeProductPriceStatusEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public static ChangeProductPriceStatusEnum convert(Integer code) {
        for (ChangeProductPriceStatusEnum obj : values()) {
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
