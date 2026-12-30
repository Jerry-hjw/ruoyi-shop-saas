package com.ruoyi.pay.sdk.uepay.model.enums;


public enum UePayTradeStateEnum {
    SUCCESS("SUCCESS","支付成功"),
    USERPAYING("USERPAYING","用戶支付中"),
    PAYERROR("PAYERROR","支付失敗"),
    BACKOUT("BACKOUT","已撤銷"),
    REFUND("REFUND","退款申請中"),
    REFUNDNO("REFUNDNO","退款申請被駁回"),
    REFUNDYES("REFUNDYES","退款成功");

    private String code;
    private String name;

    private UePayTradeStateEnum(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public static UePayTradeStateEnum convert(String code) {
        for (UePayTradeStateEnum obj : values()) {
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
