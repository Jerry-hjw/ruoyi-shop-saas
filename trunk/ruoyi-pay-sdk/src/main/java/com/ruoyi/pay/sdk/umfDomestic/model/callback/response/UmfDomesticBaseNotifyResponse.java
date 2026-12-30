package com.ruoyi.pay.sdk.umfDomestic.model.callback.response;

import com.google.gson.annotations.SerializedName;
import lombok.Data;

/**
 * @author ruoyi
 */
@Data
public class UmfDomesticBaseNotifyResponse {

    @SerializedName("mer_id")
    private String merId;

    @SerializedName("sign_type")
    private String signType;

    private String sign;

    private String version = "4.0";

    @SerializedName("ret_code")
    private String retCode;

    @SerializedName("ret_msg")
    private String retMsg;

}
