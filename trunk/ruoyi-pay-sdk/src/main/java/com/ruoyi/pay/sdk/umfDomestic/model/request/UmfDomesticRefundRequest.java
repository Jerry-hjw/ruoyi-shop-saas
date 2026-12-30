package com.ruoyi.pay.sdk.umfDomestic.model.request;

import com.google.gson.annotations.SerializedName;
import lombok.Data;

/**
 * @author ruoyi
 */
@Data
public class UmfDomesticRefundRequest extends UmfDomesticBaseRequest {

    @SerializedName("mer_date")
    private String merDate;

    @SerializedName("notify_url")
    private String notifyUrl;

    @SerializedName("refund_no")
    private String refundNo;

    @SerializedName("order_id")
    private String orderId;

    @SerializedName("org_amount")
    private String orgAmount;

    @SerializedName("refund_amount")
    private String refundAmount;

}
