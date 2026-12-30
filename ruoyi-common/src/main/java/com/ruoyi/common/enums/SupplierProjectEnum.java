package com.ruoyi.common.enums;

/**
 * 供应商项目
 *
 * @author haojun.wu
 */
public enum SupplierProjectEnum {

    //
    TRADE_COLLECTION(0, "交易收款"),
    TRADE_COLLECTION_REFUND(1, "交易退回"),
    MONTHLY_SETTLE(2, "月结清算");


    private Integer code;

    private String name;

    SupplierProjectEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public int original() {
        return this.code;
    }

    /**
     * 如果传入的 code 为空， 则默认为交易收款
     *
     * @param code code
     * @return ProjectEnum
     */
    public static SupplierProjectEnum convert(Integer code) {
        if (code == null) {
            return TRADE_COLLECTION;
        }
        for (SupplierProjectEnum projectEnum : values()) {
            if (projectEnum.code.equals(code)) {
                return projectEnum;
            }
        }
        return TRADE_COLLECTION;
    }

    public Integer getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public void setName(String name) {
        this.name = name;
    }

}

