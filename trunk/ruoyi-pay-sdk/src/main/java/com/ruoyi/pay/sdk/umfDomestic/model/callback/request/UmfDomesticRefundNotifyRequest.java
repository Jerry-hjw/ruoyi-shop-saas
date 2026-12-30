package com.ruoyi.pay.sdk.umfDomestic.model.callback.request;

import com.google.gson.annotations.SerializedName;
import lombok.Data;

/**
 * @author ruoyi
 */
@Data
public class UmfDomesticRefundNotifyRequest extends UmfDomesticBaseNotifyRequest {

    @SerializedName("refund_no")
    private String refundNo;

    @SerializedName("order_id")
    private String orderId;

    @SerializedName("mer_date")
    private String merDate;

    @SerializedName("refund_state")
    private String refundState;

    @SerializedName("refund_amt")
    private String refundAmt;

    @SerializedName("error_code")
    private String errorCode;

    @SerializedName("settle_date")
    private String settleDate;

}
