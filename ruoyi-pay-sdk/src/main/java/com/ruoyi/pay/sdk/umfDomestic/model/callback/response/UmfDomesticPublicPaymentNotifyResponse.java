package com.ruoyi.pay.sdk.umfDomestic.model.callback.response;

import com.google.gson.annotations.SerializedName;
import lombok.Data;

/**
 * @author ruoyi
 */
@Data
public class UmfDomesticPublicPaymentNotifyResponse extends UmfDomesticBaseNotifyResponse {

    @SerializedName("mer_date")
    private String merDate;

    @SerializedName("order_id")
    private String orderId;

}
