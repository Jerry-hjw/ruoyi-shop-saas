package com.ruoyi.pay.sdk.dhjt.model.response;

import lombok.Data;

@Data
public class DhjtQueryResponse {

    private String errCode;
    private String errMsg;
    private String merOrderId;
    private String status;
    private String refundStatus;

}
