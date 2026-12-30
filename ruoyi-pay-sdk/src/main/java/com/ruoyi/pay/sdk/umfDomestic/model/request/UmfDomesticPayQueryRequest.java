package com.ruoyi.pay.sdk.umfDomestic.model.request;

import com.alibaba.fastjson.JSON;
import com.google.gson.annotations.SerializedName;
import com.ruoyi.pay.sdk.umf.util.JsonUtils;
import lombok.Data;

import java.util.Map;

/**
 * @author ruoyi
 */
@Data
public class UmfDomesticPayQueryRequest extends UmfDomesticBaseRequest {

    @SerializedName("order_type")
    private String orderType;

    @SerializedName("order_id")
    private String orderId;

    @SerializedName("mer_date")
    private String merDate;

    @SerializedName("trade_no")
    private String tradeNo;


}
