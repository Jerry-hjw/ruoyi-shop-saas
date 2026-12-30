package com.ruoyi.pay.sdk.umf.model;

import com.google.gson.annotations.SerializedName;
import com.ruoyi.pay.sdk.umf.model.response.Response;
import com.umf.api.payments.Amount;
import com.umf.api.payments.enums.RefundState;
import lombok.Data;

@Data
public class RefundInfos extends Response {

    private Amount amount;

    @SerializedName("refund_state")
    private RefundState state;

    @SerializedName("refund_time")
    private String refundTime;

    @SerializedName("mer_reference_id")
    private String merReferenceId;

}
