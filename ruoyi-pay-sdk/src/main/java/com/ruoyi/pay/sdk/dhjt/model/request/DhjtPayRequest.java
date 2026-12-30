package com.ruoyi.pay.sdk.dhjt.model.request;

import lombok.Data;

@Data
public class DhjtPayRequest extends DhjtCommonRequest {

    private String msgId;

    private Long totalAmount;

    private String notifyUrl;

    private String returnUrl;

}
