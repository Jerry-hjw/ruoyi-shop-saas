package com.ruoyi.pay.sdk.umfDomestic.model.request;

import com.google.gson.annotations.SerializedName;
import lombok.Data;

/**
 * @author ruoyi
 */
@Data
public class UmfDomesticCancelTradeRequest extends UmfDomesticBaseRequest {

    @SerializedName("mer_date")
    private String merDate;

    @SerializedName("order_id")
    private String orderId;

    private String amount;

}
