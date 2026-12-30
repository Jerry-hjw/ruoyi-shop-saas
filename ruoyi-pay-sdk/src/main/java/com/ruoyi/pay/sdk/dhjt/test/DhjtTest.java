package com.ruoyi.pay.sdk.dhjt.test;

import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.pay.sdk.dhjt.core.DhjtApi;
import com.ruoyi.pay.sdk.dhjt.core.DhjtBuilder;
import com.ruoyi.pay.sdk.dhjt.model.enums.DhjtMsgTypeEnum;
import com.ruoyi.pay.sdk.dhjt.model.request.DhjtPayQueryRequest;
import com.ruoyi.pay.sdk.dhjt.model.request.DhjtPayRequest;
import com.ruoyi.pay.sdk.dhjt.model.request.DhjtRefundQueryRequest;
import com.ruoyi.pay.sdk.dhjt.model.request.DhjtRefundRequest;
import org.apache.commons.lang3.RandomStringUtils;

import java.util.Date;

public class DhjtTest {

    public static void main(String[] args) {
        refundQueryTest();
    }

    private static void payTest(){

        DhjtPayRequest request = new DhjtPayRequest();
        request.setVersion("20191031");
        request.setMsgId("4217");
        request.setMsgType(DhjtMsgTypeEnum.WX.getCode());
        request.setRequestTimestamp(DateUtils.parseDateToStr("yyyy-MM-dd HH:mm:ss", new Date()));
        String outOrderId = "4217" + DateUtils.parseDateToStr("yyyyMMddHHmmssSSS", new Date()) + RandomStringUtils.randomNumeric(7);
        request.setMerOrderId(outOrderId);
        request.setMid("89844045921AADX");
        request.setTid("UYGY08G6");
        request.setInstMid("YUEDANDEFAULT");
        request.setSignType("SM3");

        request.setNotifyUrl("http://__REDACTED_DOMAIN__:8181/shop-app/ums/backend");
        request.setTotalAmount(1L);

//        DhjtBuilder builder = DhjtBuilder.newBuilder("udik876ehjde32dU61edsxsf");
        DhjtBuilder builder = DhjtBuilder.newBuilder("QBik00ox10dDFJboQPs8u76gkhcNNbAn");
        DhjtApi api = builder.build();
//        String url = api.pay().payWx(request, "https://dhjt-uat.chinaums.com/harbor/payapi");
        String url = api.pay().pay(request,"https://dhjt2.chinaums.com/queryService/UmsWebPayPlugins");
        String ss = url;
    }

    private static void payYunTest(){

        DhjtPayRequest request = new DhjtPayRequest();
        request.setVersion("20191031");
        request.setMsgId("4217");
        request.setMsgType(DhjtMsgTypeEnum.YUN.getCode());
        request.setRequestTimestamp(DateUtils.parseDateToStr("yyyy-MM-dd HH:mm:ss", new Date()));
        String outOrderId = "4217" + DateUtils.parseDateToStr("yyyyMMddHHmmssSSS", new Date()) + RandomStringUtils.randomNumeric(7);
        request.setMerOrderId(outOrderId);
        request.setMid("89844045921AADX");
        request.setTid("UYGY08G6");
//        request.setInstMid("YUEDANDEFAULT");
        request.setInstMid("H5DEFAULT");
        request.setSignType("SM3");

        request.setNotifyUrl("http://__REDACTED_DOMAIN__:8181/shop-app/ums/backend");
        request.setReturnUrl("http://__REDACTED_DOMAIN__:8181/shop-app/ums/frontend");
        request.setTotalAmount(1L);

        DhjtBuilder builder = DhjtBuilder.newBuilder("QBik00ox10dDFJboQPs8u76gkhcNNbAn");
//        DhjtBuilder builder = DhjtBuilder.newBuilder("udik876ehjde32dU61edsxsf");
        DhjtApi api = builder.build();
//        String url = api.pay().pay(request, "https://dhjt-uat.chinaums.com/harbor/payapi");
        String url = api.pay().pay(request, "https://dhjt2.chinaums.com/queryService/UmsWebPayPlugins");
        String ss = url;
    }

    private static void queryTest() {
        DhjtPayQueryRequest request = new DhjtPayQueryRequest();
        request.setVersion("20191031");
        request.setMsgType(DhjtMsgTypeEnum.QUERY.getCode());
        request.setRequestTimestamp(DateUtils.parseDateToStr("yyyy-MM-dd HH:mm:ss", new Date()));
        request.setMerOrderId("4217202403011521378742650344");
        request.setMid("89844045921AADX");
        request.setTid("UYGY08G6");
        request.setInstMid("H5DEFAULT");
//        request.setInstMid("YUEDANDEFAULT");

        request.setSignType("SM3");
        request.setBillDate("2024-03-01");

//        DhjtBuilder builder = DhjtBuilder.newBuilder("udik876ehjde32dU61edsxsf");
        DhjtBuilder builder = DhjtBuilder.newBuilder("QBik00ox10dDFJboQPs8u76gkhcNNbAn");
        DhjtApi api = builder.build();
//        api.query().query(request, "https://dhjt-uat.chinaums.com/harbor/payapi");
        api.query().query(request, "https://dhjt2.chinaums.com/queryService/UmsWebPayPlugins");

    }

    private static void refundTest() {
        DhjtRefundRequest request = new DhjtRefundRequest();
        request.setVersion("20191031");
        request.setMsgType(DhjtMsgTypeEnum.REFUND.getCode());
        request.setRequestTimestamp(DateUtils.parseDateToStr("yyyy-MM-dd HH:mm:ss", new Date()));
        request.setMerOrderId("4217202403011521378742650344");
        request.setMid("89844045921AADX");
        request.setTid("UYGY08G6");
//        request.setInstMid("YUEDANDEFAULT");
        request.setInstMid("H5DEFAULT");
        request.setSignType("SM3");

        request.setBillDate("2024-03-01");
        request.setRefundAmount(1L);
        String refundOrderId = "4217" + DateUtils.parseDateToStr("yyyyMMddHHmmssSSS", new Date()) + RandomStringUtils.randomNumeric(7);
        request.setRefundOrderId(refundOrderId);

//        DhjtBuilder builder = DhjtBuilder.newBuilder("udik876ehjde32dU61edsxsf");
        DhjtBuilder builder = DhjtBuilder.newBuilder("QBik00ox10dDFJboQPs8u76gkhcNNbAn");
        DhjtApi api = builder.build();
//        api.refund().refund(request, "https://dhjt-uat.chinaums.com/harbor/payapi");
        api.refund().refund(request, "https://dhjt2.chinaums.com/queryService/UmsWebPayPlugins");
    }


    private static void refundQueryTest() {
        DhjtRefundQueryRequest request = new DhjtRefundQueryRequest();
        request.setVersion("20191031");
        request.setMsgType(DhjtMsgTypeEnum.REFUND_QUERY.getCode());
        request.setRequestTimestamp(DateUtils.parseDateToStr("yyyy-MM-dd HH:mm:ss", new Date()));
        request.setMerOrderId("4217202403011521378742650344");
        request.setMid("89844045921AADX");
        request.setTid("UYGY08G6");
//        request.setInstMid("YUEDANDEFAULT");
        request.setInstMid("H5DEFAULT");
        request.setSignType("SM3");

        request.setBillDate("2024-03-01");
        request.setRefundOrderId("4217202403011541011552655692");

//        DhjtBuilder builder = DhjtBuilder.newBuilder("udik876ehjde32dU61edsxsf");
        DhjtBuilder builder = DhjtBuilder.newBuilder("QBik00ox10dDFJboQPs8u76gkhcNNbAn");
        DhjtApi api = builder.build();
//        api.query().queryRefund(request, "https://dhjt-uat.chinaums.com/harbor/payapi");
        api.query().queryRefund(request, "https://dhjt2.chinaums.com/queryService/UmsWebPayPlugins");

    }


}
