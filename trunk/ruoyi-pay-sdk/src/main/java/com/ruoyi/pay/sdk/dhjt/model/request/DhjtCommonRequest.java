package com.ruoyi.pay.sdk.dhjt.model.request;

import lombok.Data;

@Data
public class DhjtCommonRequest {

    private String version;
    /**
     * 	微信：WXPay.jsPay -- 微信公众号前端跳转方式支付
     *  银联云闪付（走银联全渠道）：uac.order --H5支付
     *
     */
    private String msgType;

    private String requestTimestamp;

    private String mid;

    private String tid;

    private String instMid;

    private String merOrderId;

    private String signType;

    private String sign;

}
