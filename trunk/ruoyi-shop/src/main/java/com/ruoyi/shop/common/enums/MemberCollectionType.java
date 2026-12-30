package com.ruoyi.shop.common.enums;

/**
 * 收藏商品类型
 *
 * @author ruoyi
 */
public enum MemberCollectionType {

    NORMAL(0, "普通商品"),
    CHOSEN(1, "精选活动"),
    SECOND_KILL(2, "秒杀活动");

    private final Integer code;
    private final String info;

    MemberCollectionType(Integer code, String info) {
        this.code = code;
        this.info = info;
    }

    public static String getInfo(Integer code) {
        for (MemberCollectionType couponType : values()) {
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
