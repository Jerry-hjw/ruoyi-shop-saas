package com.ruoyi.common.enums;

public enum ShopAdvertisementStatusEnums {

    IN_PROGRESS("0", "上线"),
    THE_END("1", "下线");

    private String code;

    private String name;

    ShopAdvertisementStatusEnums(String code, String name) {
        this.code = code;
        this.name = name;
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
