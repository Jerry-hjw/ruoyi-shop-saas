package com.ruoyi.pay.sdk.umfDomestic.model.request;

import com.google.gson.annotations.SerializedName;
import lombok.Data;

/**
 * @author ruoyi
 */
@Data
public class UmfDomesticPublicPaymentRequest extends UmfDomesticBaseRequest {

    @SerializedName("mer_date")
    private String merDate;

    @SerializedName("notify_url")
    private String notifyUrl;

    @SerializedName("ret_url")
    private String retUrl;

    @SerializedName("amt_type")
    private String amtType = "RMB";

    @SerializedName("goods_id")
    private String goodsId;

    @SerializedName("goods_inf")
    private String goodsInf;

    @SerializedName("order_id")
    private String orderId;

    private String amount;

    @SerializedName("mer_priv")
    private String merPriv;

    @SerializedName("user_ip")
    private String userIp;

    private String expand;

    @SerializedName("expire_time")
    private String expireTime;

    @SerializedName("is_public_number")
    private String isPublicNumber = "Y";

}
