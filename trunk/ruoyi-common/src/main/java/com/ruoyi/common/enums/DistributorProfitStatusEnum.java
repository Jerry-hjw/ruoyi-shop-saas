package com.ruoyi.common.enums;

/**
 * 分销商利润状态
 */
public enum DistributorProfitStatusEnum {

    //
    INCOME(0, "收入"),
    EXPEND(1, "支出")
    ;

    private Integer code;
    private String name;

    DistributorProfitStatusEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public int original() {
        return this.code;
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
