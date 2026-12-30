package com.ruoyi.pay.sdk.umfDomestic.model.response;

import com.google.gson.annotations.SerializedName;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.pay.sdk.umf.enums.UmfRetCodeEnum;
import lombok.Data;

/**
 * @author ruoyi
 */
@Data
public class UmfDomesticCancelTradeResponse extends UmfDomesticBaseResponse {

    @SerializedName("mer_date")
    private String merDate;

    @SerializedName("order_id")
    private String orderId;

    @SerializedName("trade_no")
    private String tradeNo;

    @SerializedName("pay_date")
    private String payDate;

    private String amount;

    @SerializedName("amt_type")
    private String amtType;

    @SerializedName("pay_type")
    private String payType;

    @SerializedName("media_id")
    private String mediaId;

    @SerializedName("media_type")
    private String mediaType;

    @SerializedName("gate_id")
    private String gateId;

    @SerializedName("trade_state")
    private String tradeState;

    @SerializedName("settle_date")
    private String settleDate;

    @SerializedName("bank_check_state")
    private String bankCheckState;

    @SerializedName("mer_priv")
    private String merPriv;

    @SerializedName("user_ip")
    private String userIp;

    @SerializedName("expire_time")
    private String expireTime;

    @SerializedName("pay_seq")
    private String paySeq;

    @SerializedName("product_id")
    private String productId;

    @SerializedName("refund_amt")
    private String refundAmt;

    @SerializedName("orig_retcode")
    private String origRetcode;

    @SerializedName("orig_retmsg")
    private String origRetmsg;

    public boolean isSuccess(){
        if(StringUtils.isNotEmpty(this.getRetCode()) && (UmfRetCodeEnum.CODE_0000.getCode().equals(this.getRetCode()))){
            return true;
        }else{
            return false;
        }
    }

}
