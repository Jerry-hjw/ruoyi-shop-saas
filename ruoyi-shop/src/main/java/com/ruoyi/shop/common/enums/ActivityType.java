package com.ruoyi.shop.common.enums;

/**
 * 用户状态
 *
 * @author ruoyi
 */
public enum ActivityType
{
    COMMON(0, "普通商品"),
    ACTIVITY(1, "精选活动"),
    SECKILL(2, "秒杀活动");

    private final Integer code;
    private final String info;

    ActivityType(Integer code, String info)
    {
        this.code = code;
        this.info = info;
    }

    public static String getInfo(Integer code) {
        for (ActivityType productType : values()) {
            if (productType.code.equals(code)) {
                return productType.getInfo();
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
