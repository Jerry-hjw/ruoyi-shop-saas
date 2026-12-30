package com.ruoyi.pay.sdk.uepay.test;

import com.ruoyi.common.utils.uuid.IdUtils;
import com.ruoyi.pay.sdk.uepay.core.UePayApi;
import com.ruoyi.pay.sdk.uepay.core.UePayBuilder;
import com.ruoyi.pay.sdk.uepay.model.request.UeCommonRequest;
import com.ruoyi.pay.sdk.uepay.model.request.UePayRequest;
import com.ruoyi.pay.sdk.uepay.model.request.UeQueryRequest;
import com.ruoyi.pay.sdk.uepay.model.request.UeRefundRequest;

public class UePayTest {

    public static void main(String[] args) {
        queryTest();
    }

    private static void payTest(){
        UePayRequest payRequest = new UePayRequest();
        payRequest.setAmt("50000000");
        payRequest.setBody("Desc");
        payRequest.setDetail("Detail");
        payRequest.setPayMethod("wx");
        payRequest.setNotifyUrl("http://__REDACTED_IP__:8888/shop-app/uepay/callback");
        payRequest.setOpenid("oFLkf6Zr_pyPlcHSBM8TTS3Y3zms");
        payRequest.setOrderNo("20230815135500-1");
        payRequest.setSpbillCreateIp("__REDACTED_IP__");
        payRequest.setAttach("Test");

        UeCommonRequest request = new UeCommonRequest();
        request.setRequestType("JSAPI");
        request.setAppSource("2");
        request.setAppVersion("1.3");
        request.setMerchantNo("0760100i0127460");
        request.setTradeType("JSAPI");
        request.setArguments(payRequest);

        UePayBuilder builder = UePayBuilder.newBuilder("85de9a13aa93475c484d17a4ab64c6f2");
        UePayApi api = builder.build();
        api.pay().payWx(request, "https://gateway.uepay.mo/weChatPay/entry.do");
    }

    private static void refundTest() {
        UeRefundRequest refundRequest = new UeRefundRequest();
        refundRequest.setRefundAmt("103");
        refundRequest.setRefundOrderNo(IdUtils.fastSimpleUUID());
        refundRequest.setPayMethod("wx");
        refundRequest.setNotifyUrl("http://__REDACTED_DOMAIN__/shop-app/uepay/callback");
        refundRequest.setTranNo("2023081515101466275817");
        UeCommonRequest request = new UeCommonRequest();
        request.setRequestType("REFUND");
        request.setAppSource("2");
        request.setAppVersion("1.3");
        request.setMerchantNo("0760100i0127460");
        request.setTradeType("JSAPI");
        request.setArguments(refundRequest);

        UePayBuilder builder = UePayBuilder.newBuilder("85de9a13aa93475c484d17a4ab64c6f2");
        UePayApi api = builder.build();
        api.refund().refund(request, "https://gateway.uepay.mo/weChatPay/entry.do");
    }

    private static void queryTest() {
        UeQueryRequest queryRequest = new UeQueryRequest();
        queryRequest.setTranNo("2023081515100382502526");

        UeCommonRequest request = new UeCommonRequest();
        request.setRequestType("QUERY");
        request.setAppSource("2");
        request.setAppVersion("1.3");
        request.setMerchantNo("0760100i0127460");
        request.setTradeType("JSAPI");
        request.setArguments(queryRequest);

        UePayBuilder builder = UePayBuilder.newBuilder("85de9a13aa93475c484d17a4ab64c6f2");
        UePayApi api = builder.build();
        api.query().query(request, "https://gateway.uepay.mo/weChatPay/entry.do");
    }

    }
