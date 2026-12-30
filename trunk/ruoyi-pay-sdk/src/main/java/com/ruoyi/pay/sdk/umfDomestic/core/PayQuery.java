package com.ruoyi.pay.sdk.umfDomestic.core;


import com.ruoyi.pay.sdk.umf.util.JsonUtils;
import com.ruoyi.pay.sdk.umfDomestic.model.UmfDomesticToken;
import com.ruoyi.pay.sdk.umfDomestic.model.request.UmfDomesticPayQueryRequest;
import com.ruoyi.pay.sdk.umfDomestic.model.request.UmfDomesticPublicPaymentRequest;
import com.ruoyi.pay.sdk.umfDomestic.model.response.UmfDomesticPayQueryResponse;

import java.util.Map;

/**
 * 查询组件
 *
 * @author ruoyi
 */
public class PayQuery extends UmfDomesticComponent {

    public PayQuery() {
    }

    public PayQuery(UmfDomesticToken umfDomesticToken) {
        super(umfDomesticToken);
    }

    /**
     * 查询
     *
     * @param request request
     * @return PlaceOrderResponse
     */
    public UmfDomesticPayQueryResponse query(UmfDomesticPayQueryRequest request) {
        Map map = umfDomesticToken.getUmfService().queryhistoryOrderMap(JsonUtils.fromJson(JsonUtils.toJson(request),Map.class));
        return JsonUtils.fromJson(JsonUtils.toJson(map),UmfDomesticPayQueryResponse.class);
    }
}
