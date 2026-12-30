package com.ruoyi.shop.common.enums;

/**
 * 分销商等级类型
 *
 * @author haojun.wu
 */
public enum DistributorLevelTypeEnums {

    NOT_LEVEL(-1, "普通会员"),
    ZERO_LEVEL(0, "零级分销商"),
    FIRST_LEVEL(1, "一级分销商"),
    SECOND_LEVEL(2, "二级分销商"),
    ;

    private Integer code;
    private String name;

    DistributorLevelTypeEnums(Integer code, String name) {
        this.code = code;
        this.name = name;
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
