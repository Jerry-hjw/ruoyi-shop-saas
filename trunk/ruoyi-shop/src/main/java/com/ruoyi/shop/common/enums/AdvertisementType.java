package com.ruoyi.shop.common.enums;

/**
 * 广告种类
 *
 * @author ruoyi
 */
public enum AdvertisementType {
    LINK("0", "链接"),
    BRAND("1", "品牌分类"),
    PRODUCT("2", "商品分类");

    private final String code;
    private final String info;

    AdvertisementType(String code, String info) {
        this.code = code;
        this.info = info;
    }

    public static String getInfo(String code) {
        for (AdvertisementType advertisementType : values()) {
            if (advertisementType.code.equals(code)) {
                return advertisementType.getInfo();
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
