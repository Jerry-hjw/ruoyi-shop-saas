package com.ruoyi.pay.sdk.umfDomestic.model.response;

import com.google.gson.annotations.SerializedName;
import lombok.Data;

/**
 * @author ruoyi
 */
@Data
public class UmfDomesticRefundQueryResponse extends UmfDomesticBaseResponse {

    @SerializedName("refund_state")
    private String refundState;

    @SerializedName("refund_amt")
    private String refundAmt;

}
