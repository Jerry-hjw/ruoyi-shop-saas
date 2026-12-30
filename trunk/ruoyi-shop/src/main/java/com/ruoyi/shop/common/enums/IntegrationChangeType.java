package com.ruoyi.shop.common.enums;

/**
 * 积分改变类型
 *
 * @author ruoyi
 */
public enum IntegrationChangeType {

    ADD(0, "增加"),
    REDUCE(1, "减少");

    private final Integer code;
    private final String info;

    IntegrationChangeType(Integer code, String info) {
        this.code = code;
        this.info = info;
    }

    public static String getInfo(Integer code) {
        for (IntegrationChangeType couponType : values()) {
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
