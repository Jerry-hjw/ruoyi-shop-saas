package com.ruoyi.pay.sdk.umfDomestic.core;


import com.ruoyi.pay.sdk.umf.util.JsonUtils;
import com.ruoyi.pay.sdk.umfDomestic.model.UmfDomesticToken;
import com.ruoyi.pay.sdk.umfDomestic.model.request.UmfDomesticRefundQueryRequest;
import com.ruoyi.pay.sdk.umfDomestic.model.request.UmfDomesticRefundRequest;
import com.ruoyi.pay.sdk.umfDomestic.model.response.UmfDomesticRefundQueryResponse;
import com.ruoyi.pay.sdk.umfDomestic.model.response.UmfDomesticRefundResponse;

import java.util.Map;

/**
 * 查询组件
 *
 * @author ruoyi
 */
public class RefundQuery extends UmfDomesticComponent {

    public RefundQuery() {
    }

    public RefundQuery(UmfDomesticToken umfDomesticToken) {
        super(umfDomesticToken);
    }

    /**
     * 查询
     *
     * @param request request
     * @return PlaceOrderResponse
     */
    public UmfDomesticRefundQueryResponse refundQuery(UmfDomesticRefundQueryRequest request) {
        Map map = umfDomesticToken.getUmfService().queryRefundStateMap(JsonUtils.fromJson(JsonUtils.toJson(request),Map.class));
        return JsonUtils.fromJson(JsonUtils.toJson(map),UmfDomesticRefundQueryResponse.class);
    }
}
