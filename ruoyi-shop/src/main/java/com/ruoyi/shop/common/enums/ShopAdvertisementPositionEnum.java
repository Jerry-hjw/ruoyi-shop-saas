package com.ruoyi.shop.common.enums;

/**
 * 广告轮播图
 *
 * @author ruoyi
 */
public enum ShopAdvertisementPositionEnum {

    //
    PC_HOME("0", "PC首页轮播"),
    APP_HOME("1", "APP首页轮播"),
    PC_AD_ONE("2", "PC首页导航栏广告1"),
    PC_AD_TWO("3", "PC首页导航栏广告2"),
    SMC_AD_ONE("4", "SMC APP首页轮播");

    private final String code;
    private final String info;

    ShopAdvertisementPositionEnum(String code, String info) {
        this.code = code;
        this.info = info;
    }

    public static String getInfo(String code) {
        for (ShopAdvertisementPositionEnum shopSecondkillActivityStatus : values()) {
            if (shopSecondkillActivityStatus.code.equals(code)) {
                return shopSecondkillActivityStatus.getInfo();
            }
        }
        return null;
    }

    public String getCode() {
        return code;
    }

    public String getInfo() {
        return info;
    }
}
