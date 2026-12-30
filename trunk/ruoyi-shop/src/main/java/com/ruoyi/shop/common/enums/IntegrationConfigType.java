package com.ruoyi.shop.common.enums;

/**
 * 积分规则类型
 *
 * @author ruoyi
 */
public enum IntegrationConfigType {
    OBTAIN(0, "获取"),
    CONSUME(1, "兑换");

    private final Integer code;
    private final String info;

    IntegrationConfigType(Integer code, String info) {
        this.code = code;
        this.info = info;
    }

    public static String getInfo(Integer code) {
        for (IntegrationConfigType couponType : values()) {
            if (couponType.code.equals(code)) {
                return couponType.getInfo();
            }
        }
        return null;
    }

    public Integer getCode() {
        return code;
    }

    public String getInfo() {
        return info;
    }
}
