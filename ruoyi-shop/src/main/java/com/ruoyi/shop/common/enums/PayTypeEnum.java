package com.ruoyi.shop.common.enums;

/**
 * 订单状态
 */
public enum PayTypeEnum {
    NOT(0,"未支付","not"),
    ALIPAY(1,"支付宝","alipay"),
    WECHAT(2,"微信","wechat"),
    BANK(3,"银行汇款","bank"),
    UMF_DESK(4,"联动支付-收银台","umf_desk"),
    UMF_WX_PUBLIC(5,"微信支付(跨境)","umf_wx_public"),
    UMF_BANK_CARD(6,"联动支付-银行卡支付","umf_bank_card"),
    __REDACTED_BRAND__(7,"银联UPOP","__REDACTED_BRAND__"),
    CASH(8,"现金","cash"),
    BANK_CARD(9,"银行卡","bank_card"),
    CHEQUE(10,"支票","cheque"),
    ICBCEPAY(11,"ICBCepay","ICBCepay"),
    MPAY(12,"Mpay","Mpay"),
    VISA(13,"VISA","VISA"),
    MASTER(14,"MASTER","MASTER"),
    UEPAY(15,"Uepay","Uepay"),
    BOCPAY(16,"BOCpay","BOCpay"),
    MACAU_PASS(17,"澳門通咭","macau_pass"),
    MONTHLY(18,"月結","monthly"),
    UNION_PAY(19,"银联","union_pay"),
    UMF_DOMESTIC_WX_PUBLIC(20,"微信支付(国内)","umf_domestic_wx_public"),
    UMS_DH_WX_PAY(21,"银联商务-微信支付","ums_dh_wx_pay"),
    UMS_DH_BANK_PAY(22,"银联商务-云闪付支付","ums_dh_bank_pay"),
    ;

    private Integer code;
    private String name;
    private String abbreviation;

    PayTypeEnum(Integer code, String name,String abbreviation) {
        this.code = code;
        this.name = name;
        this.abbreviation = abbreviation;
    }

    public static PayTypeEnum convert(Integer code) {
        for (PayTypeEnum obj : values()) {
            if (obj.code == code.intValue()) {
                return obj;
            }
        }
        return null;
    }
    public static String getName(Integer code) {
        for (PayTypeEnum obj : values()) {
            if (obj.code == code.intValue()) {
                return obj.getName();
            }
        }
        return null;
    }

    public static PayTypeEnum getEnumByType(String type) {
        for (PayTypeEnum obj : values()) {
            if (type.equals(obj.abbreviation.trim())) {
                return obj;
            }
        }
        return null;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAbbreviation() {
        return abbreviation;
    }

    public void setAbbreviation(String abbreviation) {
        this.abbreviation = abbreviation;
    }
}
