package com.ruoyi.pay.sdk.easylinkmall.demo;

import com.alibaba.fastjson.JSON;
import com.ruoyi.common.utils.sign.Base64;
import com.ruoyi.pay.sdk.easylinkmall.core.ElmallPay;
import com.ruoyi.pay.sdk.easylinkmall.core.ElmallPayBuilder;
import com.ruoyi.pay.sdk.easylinkmall.core.Queries;
import com.ruoyi.pay.sdk.easylinkmall.core.Refunds;
import com.ruoyi.pay.sdk.easylinkmall.model.request.ElmallPayRequest;
import com.ruoyi.pay.sdk.easylinkmall.model.request.ElmallQueryRequest;
import com.ruoyi.pay.sdk.easylinkmall.model.request.ElmallRefundRequest;
import com.ruoyi.pay.sdk.easylinkmall.model.response.ElmallPayResponse;
import com.ruoyi.pay.sdk.easylinkmall.model.response.ElmallQueryResponse;
import com.ruoyi.pay.sdk.easylinkmall.model.response.ElmallRefundResponse;
import com.ruoyi.pay.sdk.easylinkmall.util.SignatureUtil;

import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;

/**
 * 好易联网前台
 * UAT  https://__REDACTED_IP__:23331/__REDACTED_BRAND__-mall-api
 * secure key __REDACTED_SECRET__
 *
 */
public class ElmallPayDemo {
    private final static String PAY_URL_PROD = "https://payapi.gnete.com.hk/__REDACTED_BRAND__-mall-api/pay";
    private final static String PAY_URL = "https://__REDACTED_IP__:23331/__REDACTED_BRAND__-mall-api/pay";
    private final static String REFUND_URL = "https://__REDACTED_IP__:23331/__REDACTED_BRAND__-mall-api/refund";
    private final static String QUERY_URL = "https://__REDACTED_IP__:23331/__REDACTED_BRAND__-mall-api/query";

    private final static String MID = "0000000056";
    private final static String SECRET_KEY = "__REDACTED_SECRET__";

    private final static String SECRET_KEY_PROD = "__REDACTED_SECRET__";
    private final static String MID_PROD = "0000000198";


// MID 0000000056 TestMerchant（境外）
    public static void main(String[] args) {


        doPay();

    }

    public static void doPay() {
        ElmallPayRequest elPayRequest = new ElmallPayRequest();
        elPayRequest.setVersion("1.0.0");
        elPayRequest.setCharset("UTF-8");
        elPayRequest.setMerId(MID_PROD);

//        elPayRequest.setBankNumber("622088010006321");
        elPayRequest.setOrderNumber(String.valueOf(System.currentTimeMillis()));
        elPayRequest.setOrderTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(System.currentTimeMillis()));
        elPayRequest.setPaymentMode("upop");


        elPayRequest.setCustomerIp("__REDACTED_IP__");

        elPayRequest.setTransAmount("100");
        elPayRequest.setTransCurrency("HKD");

        elPayRequest.setTransTimeout("20220803200000");

        //TODO test amount
        elPayRequest.setMerReserved("");
        elPayRequest.setFrontEndUrl("/order/frontend");
        elPayRequest.setBackEndUrl("/order/BackEndUrl");

//        elPayRequest.setRiskRateInfo(Base64.encode("{\"commodityCode\":\"121010\"}".getBytes(StandardCharsets.UTF_8)));
        elPayRequest.setRiskRateInfo(Base64.encode("{commodityCode=121010&transMode=h&deliveryMode=fly}".getBytes(StandardCharsets.UTF_8)));
        System.out.println("elPayRequests setRiskRateInfo   " + new String(Base64.decode(elPayRequest.getMerReserved()) ));
        elPayRequest.setSignature(SignatureUtil.generateSignature(elPayRequest, SECRET_KEY_PROD));

        // 5.构建__REDACTED_BRAND__支付接口
        ElmallPay elmallPay = ElmallPayBuilder.newBuilder(SECRET_KEY_PROD).build();
        System.out.println("elmallPayResponse pay now " + elPayRequest);
        // 6.调用接口获取__REDACTED_BRAND__支付接口得到渠道支付信息
        ElmallPayResponse elmallPayResponse = elmallPay.pay().pay(PAY_URL_PROD, elPayRequest);
        System.out.println("elmallPayResponse " + elmallPayResponse);
        System.out.println(JSON.toJSONString(elmallPayResponse));
        String html = elmallPay.pay().buildPostHTML(elmallPayResponse,"UTF-8");
        System.out.println(html);
    }

    public static void doPayQuery() {
        ElmallQueryRequest queryReq = new ElmallQueryRequest();
        queryReq.setVersion("1.0.0");
        queryReq.setCharset("UTF-8");
        queryReq.setMerId("0000000056");

        queryReq.setOrderNumber("");//查询订单号
        queryReq.setPaymentId("");

        queryReq.setMerReserved(null);



        queryReq.setSignature(SignatureUtil.generateSignature(queryReq, SECRET_KEY));

        // 5.构建__REDACTED_BRAND__支付接口
        ElmallPay elmallPay = ElmallPayBuilder.newBuilder(SECRET_KEY).build();

        System.out.println("elmallPayResponse refund now " + queryReq);
        // 6.调用接口获取__REDACTED_BRAND__支付接口得到渠道支付信息
        Queries queries = elmallPay.query();
        ElmallQueryResponse response = queries.query(queryReq, QUERY_URL);


        System.out.println("elmallQueryResponse " + response);
        System.out.println(JSON.toJSONString(response));


    }

    public static void doRefund() {
        ElmallRefundRequest refundRequest = new ElmallRefundRequest();
        refundRequest.setVersion("1.0.0");
        refundRequest.setCharset("UTF-8");
        refundRequest.setMerId("0000000056");

        refundRequest.setOrderNumber(String.valueOf(System.currentTimeMillis()));
        refundRequest.setOriginalOrderNumber("");//被退款的订单
        refundRequest.setTransAmount("100");
        refundRequest.setTransCurrency("HKD");

        refundRequest.setCallbackUrl("/order/frontend");
        refundRequest.setMerReserved("");


        System.out.println("elPayRequests setRiskRateInfo   " + new String(Base64.decode(refundRequest.getMerReserved()) ));
        refundRequest.setSignature(SignatureUtil.generateSignature(refundRequest, SECRET_KEY));

        // 5.构建__REDACTED_BRAND__支付接口
        ElmallPay elmallPay = ElmallPayBuilder.newBuilder(SECRET_KEY).build();

        System.out.println("elmallPayResponse refund now " + refundRequest);
        // 6.调用接口获取__REDACTED_BRAND__支付接口得到渠道支付信息
        Refunds refunds = elmallPay.refund();
        ElmallRefundResponse refundResponse = refunds.refund(REFUND_URL, refundRequest);



        System.out.println("elmallPayResponse " + refundResponse);
        System.out.println(JSON.toJSONString(refundResponse));


    }
}
