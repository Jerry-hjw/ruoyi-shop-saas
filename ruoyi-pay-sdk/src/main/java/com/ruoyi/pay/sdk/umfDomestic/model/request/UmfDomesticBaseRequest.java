package com.ruoyi.pay.sdk.umfDomestic.model.request;

import com.google.gson.annotations.SerializedName;
import lombok.Data;

/**
 * @author ruoyi
 */
@Data
public class UmfDomesticBaseRequest {

    private String service;

    private String charset = "UTF-8";

    @SerializedName("sign_type")
    private String signType;

    private String sign;

    @SerializedName("res_format")
    private String resFormat = "HTML";

    private String version = "4.0";

    @SerializedName("mer_id")
    private String merId;

}
