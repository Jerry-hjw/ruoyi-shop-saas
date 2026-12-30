package com.ruoyi.shop.model.api.request.body.uepay;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ruoyi.model.api.v1.request.body.RequestBody;
import com.ruoyi.pay.sdk.uepay.annotation.Signature;
import lombok.Data;

@Data
public class UePayCallBackRequestBody extends RequestBody {

    /**
     * 商戶訂單號
     */
    @Signature
    @JsonProperty("orderNo")
    private String orderNo;
    /**
     * 極易付訂單號
     */
    @Signature
    @JsonProperty("tranNo")
    private String tranNo;
    /**
     * 交易金額（(澳門元)單位：分）
     */
    @Signature
    @JsonProperty("mopAmt")
    private String mopAmt;
    /**
     * 交易金額（訂單金額(港幣)單位：分）
     */
    @Signature
    @JsonProperty("hkdAmt")
    private String hkdAmt;
    /**
     * 交易金額（(人民幣)單位：分）
     */
    @Signature
    @JsonProperty("rmbAmt")
    private String rmbAmt;
    /**
     * 交易狀態（支付成功：SUCCESS 退款成功：REFUNDYES）
     */
    @Signature
    @JsonProperty("tradeState")
    private String tradeState;
    /**
     * 支付方式
     */
    @Signature
    @JsonProperty("payMethod")
    private String payMethod;
    /**
     * 交易時間
     */
    @Signature
    @JsonProperty("tranTime")
    private String tranTime;
    /**
     * 原訂單號（退款订单才會返回該參數）
     */
    @Signature
    @JsonProperty("oldOrderNo")
    private String oldOrderNo;
    /**
     * 附加數據
     */
    @Signature
    @JsonProperty("attach")
    private String attach;
    /**
     * 簽名
     */
    @JsonProperty("sign")
    private String sign;
}
