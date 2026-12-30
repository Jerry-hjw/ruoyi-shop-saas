package com.ruoyi.pay.sdk.umfDomestic.demo;

import com.ruoyi.pay.sdk.umfDomestic.core.*;
import com.ruoyi.pay.sdk.umfDomestic.model.UmfDomesticToken;
import com.ruoyi.pay.sdk.umfDomestic.model.request.UmfDomesticPublicPaymentRequest;
import com.umf.api.service.UmfService;
import com.umf.api.service.UmfServiceImpl;

public class UmfDomesticDemo {

    public static void main(String[] args) {
        UmfService umfService = new UmfServiceImpl("60000100","pay/umf/__REDACTED_CERT_PATH__");
        UmfDomesticToken umfDomesticToken = new UmfDomesticToken();
        umfDomesticToken.setUmfService(umfService);
        UmfDomesticApi umfDomesticApi = new UmfDomesticApi(new PublicPayment(umfDomesticToken)
                ,new PayQuery(umfDomesticToken)
                ,new GeneralRefund(umfDomesticToken)
                ,new RefundQuery(umfDomesticToken)
                ,new Cancel(umfDomesticToken));
        UmfDomesticPublicPaymentRequest request = new UmfDomesticPublicPaymentRequest();
        request.setMerId("60000100");
        request.setOrderId("12312312");
        request.setGoodsInf("钻石");
        request.setMerDate("20220406");
        request.setAmount("1");
        request.setNotifyUrl("https://www.xxx.com/");
        request.setRetUrl("https://www.xxx.com/");
        String aa = umfDomesticApi.getPublicPayment().placeOrder(request);
        System.out.println(aa);
    }

}
