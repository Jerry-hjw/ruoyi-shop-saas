package com.ruoyi.model.enums;

/**
 * 統計項目枚舉
 *
 * @author haojun.wu
 */
public enum StatisticsItemEnum {

    PRICE_QUERY("0", "價格查詢"),
    HOME_PAGE_POSTER("1", "首頁海報"),
    COOKED_FOOD_CENTER("2", "熟食中心"),
    ACTIVITY_CENTER("3", "活動中心");

    private String code;
    private String name;

    StatisticsItemEnum(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public static StatisticsItemEnum convert(String code) {
        for (StatisticsItemEnum obj : values()) {
            if (obj.code.equals(code)) {
                return obj;
            }
        }
        return null;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

}
