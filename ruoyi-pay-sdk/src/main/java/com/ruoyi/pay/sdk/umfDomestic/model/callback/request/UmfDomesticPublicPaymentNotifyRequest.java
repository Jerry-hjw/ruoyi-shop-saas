package com.ruoyi.pay.sdk.umfDomestic.model.callback.request;

import com.google.gson.annotations.SerializedName;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.pay.sdk.umf.enums.UmfRetCodeEnum;
import lombok.Data;

/**
 * @author ruoyi
 */
@Data
public class UmfDomesticPublicPaymentNotifyRequest extends UmfDomesticBaseNotifyRequest {

    private String service;

    private String charset = "UTF-8";

    @SerializedName("trade_no")
    private String tradeNo;

    @SerializedName("goods_id")
    private String goodsId;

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

    @SerializedName("settle_date")
    private String settleDate;

    @SerializedName("mer_priv")
    private String merPriv;

    @SerializedName("trade_state")
    private String tradeState;

    @SerializedName("pay_seq")
    private String paySeq;

    @SerializedName("error_code")
    private String errorCode;

    @SerializedName("usr_pay_agreement_id")
    private String usrPayAgreementId;

    @SerializedName("mer_cust_id")
    private String merCustId;

    @SerializedName("gate_id")
    private String gateId;

    @SerializedName("last_four_cardid")
    private String lastFourCardid;

    @SerializedName("identity_type")
    private String identityType;

    @SerializedName("identity_code")
    private String identityCode;

    @SerializedName("card_holder")
    private String cardHolder;

    @SerializedName("open_id")
    private String openId;

    public boolean isSuccess(){
        if(StringUtils.isNotEmpty(this.getErrorCode()) && UmfRetCodeEnum.CODE_0000.getCode().equals(this.getErrorCode()) && StringUtils.isNotEmpty(this.getOrderId())){
            return true;
        }else{
            return false;
        }
    }

}
