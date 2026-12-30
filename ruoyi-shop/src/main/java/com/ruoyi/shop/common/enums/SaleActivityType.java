package com.ruoyi.shop.common.enums;

/**
 * 商品活动類型
 *
 * @author ruoyi
 */
public enum SaleActivityType {

    NORMAL(0, "普通"),
    CHOSEN(1, "精选活动"),
    SECOND_KILL(2, "秒杀活动");

    private final Integer code;
    private final String info;

    SaleActivityType(Integer code, String info) {
        this.code = code;
        this.info = info;
    }

    public static String getInfo(Integer code) {
        for (SaleActivityType type : values()) {
            if (type.code.equals(code)) {
                return type.getInfo();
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
