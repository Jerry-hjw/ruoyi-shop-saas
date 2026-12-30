package com.ruoyi.pay.sdk.umfDomestic.core;


import com.ruoyi.pay.sdk.umf.util.JsonUtils;
import com.ruoyi.pay.sdk.umfDomestic.model.UmfDomesticToken;
import com.ruoyi.pay.sdk.umfDomestic.model.request.UmfDomesticCancelTradeRequest;
import com.ruoyi.pay.sdk.umfDomestic.model.request.UmfDomesticPayQueryRequest;
import com.ruoyi.pay.sdk.umfDomestic.model.response.UmfDomesticCancelTradeResponse;
import com.ruoyi.pay.sdk.umfDomestic.model.response.UmfDomesticPayQueryResponse;

import java.util.Map;

/**
 * 查询组件
 *
 * @author ruoyi
 */
public class Cancel extends UmfDomesticComponent {

    public Cancel() {
    }

    public Cancel(UmfDomesticToken umfDomesticToken) {
        super(umfDomesticToken);
    }

    /**
     * 查询
     *
     * @param request request
     * @return PlaceOrderResponse
     */
    public UmfDomesticCancelTradeResponse cancel(UmfDomesticCancelTradeRequest request) {
        Map map = umfDomesticToken.getUmfService().cancelTradeMap(JsonUtils.fromJson(JsonUtils.toJson(request),Map.class));
        return JsonUtils.fromJson(JsonUtils.toJson(map),UmfDomesticCancelTradeResponse.class);
    }
}
