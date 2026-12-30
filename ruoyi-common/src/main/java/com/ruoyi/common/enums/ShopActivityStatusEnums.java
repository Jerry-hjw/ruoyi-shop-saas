package com.ruoyi.common.enums;

public enum ShopActivityStatusEnums {

    // 已关闭
    NOT_START("0", "未开始"),
    IN_PROGRESS("1", "已开始"),
    STOP("2", "已暂停"),
    THE_END("3", "已结束"),
    OFF_SHELF("4","下架");

    private String code;

    private String name;

    ShopActivityStatusEnums(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public static ShopActivityStatusEnums convert(String code) {
        for (ShopActivityStatusEnums seckillActivityEnums : values()) {
            if (seckillActivityEnums.code.equals(code)) {
                return seckillActivityEnums;
            }
        }
        return THE_END;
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
