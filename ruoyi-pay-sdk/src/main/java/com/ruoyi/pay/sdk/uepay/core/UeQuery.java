package com.ruoyi.pay.sdk.uepay.core;

import com.alibaba.fastjson.JSON;
import com.ruoyi.pay.sdk.uepay.model.request.UeCommonRequest;
import com.ruoyi.pay.sdk.uepay.model.response.UeCommonResponse;
import com.ruoyi.pay.sdk.uepay.model.response.UeQueryResponse;
import org.apache.commons.lang3.StringUtils;
public final class UeQuery extends UePayComponent{

    private final String secretKey;

    public UeQuery(String secretKey) {
        this.secretKey = secretKey;
    }

    public UeCommonResponse query(UeCommonRequest request, String url) {
        // 1.检查参数是否合法
        this.checkParams(request);
        // 2.生成验签信息
        request.setClientSign(this.generateSignature(request, this.secretKey));
        // 3.发送报文至渠道
        String para = JSON.toJSONString(request);
        String resp = this.postToChannel(url, para);
        if (StringUtils.isNotEmpty(resp)) {
            UeCommonResponse response = JSON.parseObject(resp, UeCommonResponse.class);
            if (StringUtils.isNotEmpty(response.getResults())) {
                response.setResultObj(JSON.parseObject(response.getResults(), UeQueryResponse.class));
            }
            return response;
        }
        return null;
    }

}
