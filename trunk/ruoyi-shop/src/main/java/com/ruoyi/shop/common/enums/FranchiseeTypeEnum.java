package com.ruoyi.shop.common.enums;

public enum FranchiseeTypeEnum {
    JUNIOR_FRANCHISEE(0, "初级加盟商"),
    SENIOR_FRANCHISEE(1, "高级加盟商"),
    REGIONAL_FRANCHISEE(2, "区域加盟商"),
    PROVINCIAL_FRANCHISEE(3,"省级加盟商");

    private Integer code;
    private String name;

    FranchiseeTypeEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public static FranchiseeTypeEnum convert(Integer code) {
        for (FranchiseeTypeEnum obj : values()) {
            if (obj.code == code.intValue()) {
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
