package com.ruoyi.pay.sdk.umf.model;

import com.google.gson.annotations.SerializedName;
import com.ruoyi.pay.sdk.umf.model.response.Response;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class RefundModel extends Response {

    @SerializedName("refund_infos")
    private List<RefundInfos> refundInfosList;

}
