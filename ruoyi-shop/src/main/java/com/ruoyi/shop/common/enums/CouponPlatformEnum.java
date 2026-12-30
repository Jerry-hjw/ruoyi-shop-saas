package com.ruoyi.shop.common.enums;

/**
 * 优惠券获取类型
 *
 * @author ruoyi
 */
public enum CouponPlatformEnum
{
    ALL(0, "全部"),
    APP(1, "移动"),
    PC(2, "PC");

    private final Integer code;
    private final String info;

    CouponPlatformEnum(Integer code, String info)
    {
        this.code = code;
        this.info = info;
    }

    public static String getInfo(Integer code) {
        for (CouponPlatformEnum couponPlatformEnum : values()) {
            if (couponPlatformEnum.code.equals(code)) {
                return couponPlatformEnum.getInfo();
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
