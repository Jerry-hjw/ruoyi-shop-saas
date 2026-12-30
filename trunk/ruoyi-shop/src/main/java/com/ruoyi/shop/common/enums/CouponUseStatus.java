package com.ruoyi.shop.common.enums;

/**
 * 用户状态
 * 
 * @author ruoyi
 */
public enum CouponUseStatus
{
    UNUSED(0, "未使用"),
    USED(1, "已使用"),
    EXPIRED(2, "已过期");

    private final Integer code;
    private final String info;

    CouponUseStatus(Integer code, String info)
    {
        this.code = code;
        this.info = info;
    }

    public static String getInfo(Integer code) {
        for (CouponUseStatus couponUseStatus : values()) {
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
