package com.ruoyi.shop.common.enums;

/**
 * 优惠券获取类型
 * 
 * @author ruoyi
 */
public enum CouponGainType
{
    COMMON(0, "全场赠券"),
    USER(1, "会员赠券"),
    BUY(2, "购物赠券"),
    REGISTERED(3, "注册赠券");

    private final Integer code;
    private final String info;

    CouponGainType(Integer code, String info)
    {
        this.code = code;
        this.info = info;
    }

    public static String getInfo(Integer code) {
        for (CouponGainType couponGainType : values()) {
            if (couponGainType.code.equals(code)) {
                return couponGainType.getInfo();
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
