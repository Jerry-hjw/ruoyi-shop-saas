package com.ruoyi.pay.sdk.umfDomestic.core;


import com.ruoyi.pay.sdk.umf.util.JsonUtils;
import com.ruoyi.pay.sdk.umfDomestic.model.UmfDomesticToken;
import com.ruoyi.pay.sdk.umfDomestic.model.request.UmfDomesticCancelTradeRequest;
import com.ruoyi.pay.sdk.umfDomestic.model.request.UmfDomesticRefundRequest;
import com.ruoyi.pay.sdk.umfDomestic.model.response.UmfDomesticCancelTradeResponse;
import com.ruoyi.pay.sdk.umfDomestic.model.response.UmfDomesticRefundResponse;

import java.util.Map;

/**
 * 查询组件
 *
 * @author ruoyi
 */
public class GeneralRefund extends UmfDomesticComponent {

    public GeneralRefund() {
    }

    public GeneralRefund(UmfDomesticToken umfDomesticToken) {
        super(umfDomesticToken);
    }

    /**
     * 查询
     *
     * @param request request
     * @return PlaceOrderResponse
     */
    public UmfDomesticRefundResponse refund(UmfDomesticRefundRequest request) {
        Map map = umfDomesticToken.getUmfService().generalRefundMap(JsonUtils.fromJson(JsonUtils.toJson(request),Map.class));
        return JsonUtils.fromJson(JsonUtils.toJson(map),UmfDomesticRefundResponse.class);
    }
}
