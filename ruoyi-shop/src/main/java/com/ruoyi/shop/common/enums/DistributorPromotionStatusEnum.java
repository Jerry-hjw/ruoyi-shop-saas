package com.ruoyi.shop.common.enums;

public enum DistributorPromotionStatusEnum {
    NOT_STARTED(0,"未开始"),
    STARTED(1, "已开始"),
    DEACTIVATED(2, "已停用"),
    OVER(3, "已结束");

    private Integer code;
    private String info;

    DistributorPromotionStatusEnum(Integer code, String info) {
        this.code = code;
        this.info = info;
    }

    public static DistributorPromotionStatusEnum convert(Integer code) {
        for (DistributorPromotionStatusEnum obj : values()) {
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

    public String getInfo() {
        return info;
    }

    public void setInfo(String info) {
        this.info = info;
    }
}
