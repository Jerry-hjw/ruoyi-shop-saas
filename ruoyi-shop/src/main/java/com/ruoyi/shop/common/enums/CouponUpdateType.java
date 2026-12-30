package com.ruoyi.shop.common.enums;

/**
 * 用户状态
 *
 * @author ruoyi
 */
public enum CouponUpdateType
{
    RECEIVE(0, "领取"),
    USE(1, "使用");

    private final Integer code;
    private final String info;

    CouponUpdateType(Integer code, String info)
    {
        this.code = code;
        this.info = info;
    }

    public static String getInfo(Integer code) {
        for (CouponUpdateType couponUseStatus : values()) {
            if (couponUseStatus.code.equals(code)) {
                return couponUseStatus.getInfo();
            }
        }
        return null;
    }

    public Integer getCode()
    {
        return code;
    }

    public String getInfo()
    {
        return info;
    }
}
