package com.ruoyi.pay.sdk.dhjt.model.enums;

/**
 * 银联商务大华捷通综合支付 msgType
 * @author zhengyu
 *
 */
public enum DhjtMsgTypeEnum {

	WX("WXPay.jsPay", "微信"),
    YUN("uac.order", "银联云闪付"),
    QUERY("query","支付查询"),
    REFUND_QUERY("refundQuery","支付查询"),
    REFUND("refund", "退款");//退款交易时，填入此固定值

    private String code;
    private String name;
    private DhjtMsgTypeEnum(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public static DhjtMsgTypeEnum convert(String code) {
        for (DhjtMsgTypeEnum obj : values()) {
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
