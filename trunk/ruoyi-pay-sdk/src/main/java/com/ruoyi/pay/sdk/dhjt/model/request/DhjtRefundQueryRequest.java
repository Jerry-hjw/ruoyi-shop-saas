package com.ruoyi.pay.sdk.dhjt.model.request;

import lombok.Data;

@Data
public class DhjtRefundQueryRequest extends DhjtCommonRequest{

    private String billDate;
    private String refundOrderId;

}
