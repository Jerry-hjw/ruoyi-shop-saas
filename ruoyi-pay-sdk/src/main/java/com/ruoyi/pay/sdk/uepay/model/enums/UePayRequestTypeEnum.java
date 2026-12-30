package com.ruoyi.pay.sdk.uepay.model.enums;

public enum UePayRequestTypeEnum {
    JSAPI("JSAPI","微信公眾號支付"),
    REFUND("REFUND","微信退款"),
    QUERY("QUERY","微信交易查詢");

    private String code;
    private String name;

    private UePayRequestTypeEnum(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public static UePayRequestTypeEnum convert(String code) {
        for (UePayRequestTypeEnum obj : values()) {
            if (obj.code.equals(code))
                return obj;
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
