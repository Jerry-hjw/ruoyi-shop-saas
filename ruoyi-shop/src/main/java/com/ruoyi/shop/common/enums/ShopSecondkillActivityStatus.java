package com.ruoyi.shop.common.enums;

/**
 * 用户状态
 *
 * @author ruoyi
 */
public enum ShopSecondkillActivityStatus
{
    NOTSTART("0", "未开始"),
    START("1", "已开始"),
    PAUSED("2", "已暂停"),
    OVER("3", "已开始");

    private final String code;
    private final String info;

    ShopSecondkillActivityStatus(String code, String info)
    {
        this.code = code;
        this.info = info;
    }

    public static String getInfo(String code) {
        for (ShopSecondkillActivityStatus shopSecondkillActivityStatus : values()) {
            if (shopSecondkillActivityStatus.code.equals(code)) {
                return shopSecondkillActivityStatus.getInfo();
            }
        }
        return null;
    }

    public String getCode()
    {
        return code;
    }

    public String getInfo()
    {
        return info;
    }
}
