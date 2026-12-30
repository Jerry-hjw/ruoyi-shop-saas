package com.ruoyi.pay.sdk.dhjt.model.request;

import lombok.Data;

@Data
public class DhjtRefundRequest extends DhjtCommonRequest {

    private String billDate;

    private Long refundAmount;

    private String refundOrderId;

}
