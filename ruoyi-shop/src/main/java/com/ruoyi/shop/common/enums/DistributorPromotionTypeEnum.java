package com.ruoyi.shop.common.enums;

public enum DistributorPromotionTypeEnum {

    FIXAMOUNT(0, "固定金额返佣"),
    RATIO(1, "按比例分成返佣");

    private Integer code;
    private String name;

    DistributorPromotionTypeEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public static DistributorPromotionTypeEnum convert(Integer code) {
        for (DistributorPromotionTypeEnum obj : values()) {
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

