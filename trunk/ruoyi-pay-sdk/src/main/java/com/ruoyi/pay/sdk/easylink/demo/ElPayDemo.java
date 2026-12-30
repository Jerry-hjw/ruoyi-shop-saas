package com.ruoyi.pay.sdk.easylink.demo;

import com.alibaba.fastjson.JSON;
import com.ruoyi.pay.sdk.easylink.core.ElPay;
import com.ruoyi.pay.sdk.easylink.core.ElPayBuilder;
import com.ruoyi.pay.sdk.easylink.model.request.ElPayRequest;
import com.ruoyi.pay.sdk.easylink.model.response.ElPayResponse;

import java.text.SimpleDateFormat;

public class ElPayDemo {

    public static void main(String[] args) {
        ElPayRequest elPayRequest = new ElPayRequest();
        elPayRequest.setPin("eDETiXNdEHWQbFDSRdMcQABIJGDAZBSC");
        elPayRequest.setSecPin("EibgeGiOjTFUDgKRJjbVePKQJIWJRfOi");
        elPayRequest.setChannel("70001");
        elPayRequest.setAccessKey("__REDACTED_KEY__");
        elPayRequest.setOrderCreateTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(System.currentTimeMillis()));
        elPayRequest.setCustomerIp("__REDACTED_IP__");

        //TODO test amount
        elPayRequest.setAmount("1");
        elPayRequest.setCallbackUrl("/order/backend");
        elPayRequest.setFrontendUrl("/order/frontend");
        elPayRequest.setMerchantCardNumber("__REDACTED_BANK_CARD__");
        elPayRequest.setOrderId(String.valueOf(System.currentTimeMillis()));

        // 5.构建__REDACTED_BRAND__支付接口
        ElPay elPay = ElPayBuilder.newBuilder(elPayRequest.getAccessKey()).build();
        // 6.调用接口获取__REDACTED_BRAND__支付接口得到渠道支付信息
        ElPayResponse elPayResponse = elPay.pay().pay("http://__REDACTED_IP__:19082/easyLinkApi/Payment/Pay",
                elPayRequest);
        System.out.println(JSON.toJSONString(elPayResponse));
        String html = elPay.pay().buildPostHTML(elPayResponse,"UTF-8");
        System.out.println(html);

        //callback
//        elPay.nofity().backend(null);
//        elPay.nofity().frontend(null);

    }
}
