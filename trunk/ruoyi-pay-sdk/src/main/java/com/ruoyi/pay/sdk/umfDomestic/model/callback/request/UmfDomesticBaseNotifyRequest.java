package com.ruoyi.pay.sdk.umfDomestic.model.callback.request;

import com.google.gson.annotations.SerializedName;
import lombok.Data;

/**
 * @author ruoyi
 */
@Data
public class UmfDomesticBaseNotifyRequest {

    @SerializedName("mer_id")
    private String merId;

    @SerializedName("order_id")
    private String orderId;

    @SerializedName("mer_date")
    private String merDate;

    @SerializedName("sign_type")
    private String signType;

    private String sign;

    private String version = "4.0";

}
