package com.ruoyi.pay.sdk.umfDomestic.model.request;

import com.google.gson.annotations.SerializedName;
import lombok.Data;

/**
 * @author ruoyi
 */
@Data
public class UmfDomesticRefundQueryRequest extends UmfDomesticBaseRequest {

    @SerializedName("refund_no")
    private String refundNo;

}
