package com.ruoyi.pay.sdk.dhjt.core;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.ruoyi.pay.sdk.dhjt.model.request.DhjtPayQueryRequest;
import com.ruoyi.pay.sdk.dhjt.model.request.DhjtRefundQueryRequest;
import com.ruoyi.pay.sdk.dhjt.model.response.DhjtQueryResponse;
import com.ruoyi.pay.sdk.dhjt.util.DhjtSignatureUtil;

import java.util.Map;

public class DhjtQuery extends  DhjtComponent{

    private final String secretKey;

    public DhjtQuery(String secretKey) {
        this.secretKey = secretKey;
    }

    public DhjtQueryResponse query(DhjtPayQueryRequest request, String url) {
        // 1.检查参数是否合法
        this.checkParams(request);
        // 2.生成验签信息
        request.setSign(this.generateSignature(request, this.secretKey));
        // 3.发送报文至渠道
        String resp = this.postToChannel(url, BeanUtil.beanToMap(request));
        try{
            Map<String, String> map = JSONObject.parseObject(resp, new TypeReference<Map<String, String>>() {});
            map.entrySet().removeIf(entry -> entry.getValue().isEmpty());

            String responseSign = map.get("sign").toUpperCase();
            map.remove("sign");
            String verifySign = DhjtSignatureUtil.generateSignature(map, this.secretKey);
            //验签
            if(responseSign.equals(verifySign)){
                return JSON.parseObject(resp, DhjtQueryResponse.class);
            }
        }catch (Exception ignored){

        }
        return null;
    }

    public DhjtQueryResponse queryRefund(DhjtRefundQueryRequest request, String url) {
        // 1.检查参数是否合法
        this.checkParams(request);
        // 2.生成验签信息
        request.setSign(this.generateSignature(request, this.secretKey));
        // 3.发送报文至渠道
        String resp = this.postToChannel(url, BeanUtil.beanToMap(request));
        try{
            Map<String, String> map = JSONObject.parseObject(resp, new TypeReference<Map<String, String>>() {});
            map.entrySet().removeIf(entry -> entry.getValue().isEmpty());

            String responseSign = map.get("sign").toUpperCase();
            map.remove("sign");
            String verifySign = DhjtSignatureUtil.generateSignature(map, this.secretKey);
            //验签
            if(responseSign.equals(verifySign)){
                return JSON.parseObject(resp, DhjtQueryResponse.class);
            }
        }catch (Exception ignored){

        }
        return null;
    }


}
