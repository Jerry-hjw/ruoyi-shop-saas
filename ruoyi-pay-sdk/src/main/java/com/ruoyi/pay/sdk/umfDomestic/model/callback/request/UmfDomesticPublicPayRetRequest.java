package com.ruoyi.pay.sdk.umfDomestic.model.callback.request;

import com.google.gson.annotations.SerializedName;
import com.ruoyi.pay.sdk.umfDomestic.model.response.UmfDomesticBaseResponse;
import lombok.Data;

/**
 * @author ruoyi
 */
@Data
public class UmfDomesticPublicPayRetRequest {

    @SerializedName("mer_id")
    private String merId;

    @SerializedName("order_id")
    private String orderId;

    @SerializedName("mer_date")
    private String merDate;

    private String amount;

}
