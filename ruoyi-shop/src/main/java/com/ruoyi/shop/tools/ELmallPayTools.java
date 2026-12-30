package com.ruoyi.shop.tools;

import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.utils.sign.Base64;
import com.ruoyi.common.utils.uuid.IdUtils;
import com.ruoyi.pay.sdk.easylinkmall.core.Cancel;
import com.ruoyi.pay.sdk.easylinkmall.core.ElmallPay;
import com.ruoyi.pay.sdk.easylinkmall.core.ElmallPayBuilder;
import com.ruoyi.pay.sdk.easylinkmall.core.Refunds;
import com.ruoyi.pay.sdk.easylinkmall.model.request.ElmallCancelRequest;
import com.ruoyi.pay.sdk.easylinkmall.model.request.ElmallPayRequest;
import com.ruoyi.pay.sdk.easylinkmall.model.request.ElmallPaymentQueryRequest;
import com.ruoyi.pay.sdk.easylinkmall.model.request.ElmallRefundRequest;
import com.ruoyi.pay.sdk.easylinkmall.model.response.ElmallCancelResponse;
import com.ruoyi.pay.sdk.easylinkmall.model.response.ElmallPayResponse;
import com.ruoyi.pay.sdk.easylinkmall.model.response.ElmallQueryResponse;
import com.ruoyi.pay.sdk.easylinkmall.model.response.ElmallRefundResponse;
import com.ruoyi.pay.sdk.easylinkmall.util.SignatureUtil;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.shop.domain.ShopOrderReturnApply;
import com.ruoyi.shop.service.IShopOrderReturnApplyService;
import com.ruoyi.system.service.ISysConfigService;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * @author ruoyi
 */
@Component
public class ELmallPayTools {

    public static final Logger logger = LoggerFactory.getLogger(ELmallPayTools.class);

    public static final String UTF8 = "UTF-8";

    public static final String SIGN_MERTHOD = "SHA256";

    BigDecimal AMT_100 = BigDecimal.valueOf(100L);

    @Autowired
    private ISysConfigService sysConfigService;
    @Autowired
    @Qualifier("shopOrderRefundApplyService")
    private IShopOrderReturnApplyService shopOrderRefundApplyService;

    public static void main(String[] args) {
//        String secretKey = "__REDACTED_SECRET__";
//        String url ="https://payapi.gnete.com.hk/__REDACTED_BRAND__-mall-api/refund";
//        String callbackUrl = "https://__REDACTED_IP__:23331/__REDACTED_BRAND__-mall-api/refundCallback";
//        String currency = "HKD";
//        ElmallRefundRequest request = new ElmallRefundRequest();
//        request.setVersion("1.0.0");
//        request.setCharset("UTF-8");
//        request.setMerId("0000000198");
//        request.setSignMethod(SIGN_MERTHOD);
//        request.setCallbackUrl(callbackUrl);
//        request.setOrderNumber(IdUtils.fastSimpleUUID());
//        request.setOriginalOrderNumber("20240229100833683-716");
//        request.setTransAmount(String.valueOf(1000));
//        request.setTransCurrency(currency);
//        request.setMerReserved(null);
//        request.setSignature(SignatureUtil.generateSignature(request, secretKey));
//        ElmallPay elmallPay = ElmallPayBuilder.newBuilder(secretKey).build();
//        Refunds refund = elmallPay.refund();
//        logger.info("==============ElmallPay refund request url: " + url);
//        logger.info("==============ElmallPay refund request parameter:" + JSON.toJSONString(request));
//        ElmallRefundResponse response = refund.refund(url, request);
//        logger.info("==============ElmallPay refund response:" + JSON.toJSONString(response));

    }

    public AjaxResult pay(ShopOrder shopOrder, HttpServletRequest request) {

        String secretKey = sysConfigService.getConfigValueByConfigKey("easylinkmall.config.securt.key");

        ElmallPayRequest elPayRequest = new ElmallPayRequest();
        elPayRequest.setVersion(sysConfigService.getConfigValueByConfigKey("easylinkmall.config.api.version"));
        elPayRequest.setCharset(sysConfigService.getConfigValueByConfigKey("easylinkmall.config.api.charset"));
        elPayRequest.setMerId(sysConfigService.getConfigValueByConfigKey("easylinkmall.config.merchant.id"));
        elPayRequest.setSignMethod(SIGN_MERTHOD);
//        elPayRequest.setBankNumber(sysConfigService.getConfigValueByConfigKey("easylinkmall.config.bank.numebr"));
        elPayRequest.setPaymentMode(sysConfigService.getConfigValueByConfigKey("easylinkmall.config.payment.mode"));

        elPayRequest.setCustomerIp("__REDACTED_IP__");
        elPayRequest.setFrontEndUrl(sysConfigService.getConfigValueByConfigKey("easylinkmall.config.forntend.back.url"));
        elPayRequest.setBackEndUrl(sysConfigService.getConfigValueByConfigKey("easylinkmall.config.callback.url"));

        elPayRequest.setOrderNumber(shopOrder.getOrderSn() + "-" + RandomStringUtils.randomNumeric(3));
        elPayRequest.setOrderTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(System.currentTimeMillis()));

        elPayRequest.setTransCurrency(sysConfigService.getConfigValueByConfigKey("easylinkmall.config.currency"));
        elPayRequest.setTransAmount(String.valueOf(shopOrder.getPayAmount().multiply(AMT_100).intValue()));//交易金额 ，单位为分
        elPayRequest.setTransTimeout(null);

        elPayRequest.setRiskRateInfo(Base64.encode(sysConfigService.getConfigValueByConfigKey("easylinkmall.config.riskRateInfo").getBytes(StandardCharsets.UTF_8)));


        elPayRequest.setSignature(SignatureUtil.generateSignature(elPayRequest, secretKey));

        shopOrder.setOutOrderId(elPayRequest.getOrderNumber());

        // 5.构建__REDACTED_BRAND__支付接口
        ElmallPay elmallPay = ElmallPayBuilder.newBuilder(secretKey).build();

        String payUrl = sysConfigService.getConfigValueByConfigKey("easylinkmall.config.pay.url");

        // 6.调用接口获取__REDACTED_BRAND__支付接口得到渠道支付信息
        logger.info("==============ElmallPay pay elPayRequest:" + JSON.toJSONString(elPayRequest));
        ElmallPayResponse elmallPayResponse = elmallPay.pay().pay(payUrl, elPayRequest);

        logger.info("==============ElmallPay pay elmallPayResponse:" + JSON.toJSONString(elmallPayResponse));
        //保存支付渠道返回ID
        if (elmallPayResponse != null && StringUtils.isNotEmpty(elmallPayResponse.getPaymentId())) {
            shopOrder.setChannelOrderNo(elmallPayResponse.getPaymentId());
        }
        if (elmallPayResponse != null && !"00".equals(elmallPayResponse.getRespCode())) {
            return AjaxResult.error(elmallPayResponse.getRespMsg());
        }
        String html = elmallPay.pay().buildEasylinkPostHTML(elmallPayResponse, "UTF-8");
        logger.info("==============ElmallPay html:" + elmallPayResponse.getHtml());
        return AjaxResult.success(elmallPayResponse.getHtml());
    }

    public AjaxResult refund(ShopOrder shopOrder, String returnApplyId) {
        AjaxResult ajaxResult = AjaxResult.error();

        String secretKey = sysConfigService.getConfigValueByConfigKey("easylinkmall.config.securt.key");
        String url = sysConfigService.getConfigValueByConfigKey("easylinkmall.config.refund.url");
        String callbackUrl = sysConfigService.getConfigValueByConfigKey("easylinkmall.config.refund.callback.url");
        String currency = sysConfigService.getConfigValueByConfigKey("easylinkmall.config.currency");

        ShopOrderReturnApply shopOrderReturnApply = shopOrderRefundApplyService.getById(returnApplyId);
        ElmallRefundRequest request = new ElmallRefundRequest();
        request.setVersion(sysConfigService.getConfigValueByConfigKey("easylinkmall.config.api.version"));
        request.setCharset(sysConfigService.getConfigValueByConfigKey("easylinkmall.config.api.charset"));
        request.setMerId(sysConfigService.getConfigValueByConfigKey("easylinkmall.config.merchant.id"));
        request.setSignMethod(SIGN_MERTHOD);

        request.setCallbackUrl(callbackUrl);
        request.setOrderNumber(IdUtils.fastSimpleUUID());
        request.setOriginalOrderNumber(shopOrder.getOutOrderId());
        //退款金额（除运费以外的最后退款金额）
        BigDecimal refundAmount = BigDecimal.ZERO;
        refundAmount = refundAmount.add(shopOrderReturnApply.getReturnAmount());
        if (shopOrder.getIsReturnFreight() == 1) {
            refundAmount = refundAmount.add(shopOrder.getFreightAmount());
        }
        request.setTransAmount(String.valueOf(refundAmount.multiply(AMT_100).intValue()));
        request.setTransCurrency(currency);
        request.setMerReserved(null);
        request.setSignature(SignatureUtil.generateSignature(request, secretKey));

        ElmallPay elmallPay = ElmallPayBuilder.newBuilder(secretKey).build();
        Refunds refund = elmallPay.refund();

        logger.info("==============ElmallPay refund request url: " + url);
        logger.info("==============ElmallPay refund request parameter:" + JSON.toJSONString(request));
        ElmallRefundResponse response = refund.refund(url, request);
        logger.info("==============ElmallPay refund response:" + JSON.toJSONString(response));
        //保存支付渠道返回ID
        if ("00".equals(response.getRespCode())) {
            shopOrder.setRefundMerReferenceId(request.getOrderNumber());
            ajaxResult = AjaxResult.success();
        } else {
            return AjaxResult.error("渠道返回信息:" + response.getRespMsg());
        }
        return ajaxResult;
    }

    /**
     * 撤销
     *
     * @param shopOrder
     * @param returnApplyId
     * @return
     */
    public AjaxResult cancel(ShopOrder shopOrder, String returnApplyId) {
        AjaxResult ajaxResult = AjaxResult.error();

        String secretKey = sysConfigService.getConfigValueByConfigKey("easylinkmall.config.securt.key");

        String url = sysConfigService.getConfigValueByConfigKey("easyLink.cancel.url");
        ShopOrderReturnApply shopOrderReturnApply = shopOrderRefundApplyService.getById(returnApplyId);
        ElmallCancelRequest request = new ElmallCancelRequest();
        request.setCustomerIp("__REDACTED_IP__");
        request.setCallbackUrl(sysConfigService.getConfigValueByConfigKey("easyLink.refundCallBack.url"));
        String orderId = IdUtils.fastSimpleUUID();
        request.setPaymentId(shopOrder.getChannelOrderNo());
        //退款金额(撤销只能全额退款)

        ElmallPay elmallPay = ElmallPayBuilder.newBuilder(secretKey).build();
        Cancel cancel = elmallPay.cancel();

        logger.info("==============ElmallPay cancel request url: " + url);
        logger.info("==============ElmallPay cancel request parameter:" + JSON.toJSONString(request));
        ElmallCancelResponse response = cancel.cancel(url, request,orderId);
        logger.info("==============ElmallPay cancel response:" + JSON.toJSONString(response));
        //保存支付渠道返回ID
        if ("00".equals(response.getRespCode())) {
            shopOrder.setRefundMerReferenceId(orderId);
            ajaxResult = AjaxResult.success();
        } else {
            return AjaxResult.error("渠道返回信息:" + response.getRespMsg());
        }
        return ajaxResult;
    }

    public ElmallQueryResponse payQuery(ShopOrder shopOrder) {
        String secretKey = sysConfigService.getConfigValueByConfigKey("easylinkmall.config.securt.key");
        String url = sysConfigService.getConfigValueByConfigKey("easylinkmall.config.pay.query.url");

        ElmallPaymentQueryRequest request = new ElmallPaymentQueryRequest();
        request.setVersion(sysConfigService.getConfigValueByConfigKey("easylinkmall.config.api.version"));
        request.setCharset(sysConfigService.getConfigValueByConfigKey("easylinkmall.config.api.charset"));
        request.setMerId(sysConfigService.getConfigValueByConfigKey("easylinkmall.config.merchant.id"));
        request.setSignMethod(SIGN_MERTHOD);

        request.setOrderNumber(shopOrder.getOutOrderId());
        request.setPaymentId(String.valueOf(System.currentTimeMillis()));

        request.setSignature(SignatureUtil.generateSignature(request, secretKey));

        ElmallPay elmallpay = ElmallPayBuilder.newBuilder(secretKey).build();

        logger.info("==============ElmallPay payQuery request url: " + url);
        logger.info("==============ElmallPay payQuery request parameter:" + JSON.toJSONString(request));
        ElmallQueryResponse response =  elmallpay.query().query(request, url);
        logger.info("==============ElmallPay payQuery response:" + JSON.toJSONString(response));
        return response;
    }

//    public ElQueryResponse query(ShopOrder shopOrder) {
//        String accessKey = __REDACTED_SECRET__"easyLink.accessKey");
//        String url = sysConfigService.getConfigValueByConfigKey("easyLink.query.url");
//        ElQueryRequest request = new ElQueryRequest(shopOrder.getChannelOrderNo());
//        ElPay elPay = ElPayBuilder.newBuilder(accessKey).build();
//        ElQueryResponse response = elPay.query().query(request, url);
//        logger.info("==============ElPay query:" + JSON.toJSONString(response));
//        return response;
//    }
    //检查upop支付时间
    public boolean checkTime(Date paymentTime) {
        //当前时间
        Date now = new Date();
        long nowNum = now.getTime();
        //支付时间
        long payTimeNum = paymentTime.getTime();
        //upop结算时间
        long upopTime = DateUtil.parseDateTime(DateUtil.format(paymentTime, "yyyy-MM-dd") + " 22:59:59").getTime();
        if (DateUtil.isSameDay(now, paymentTime)) {
            //当当前时间与支付时间为同一天时，如果支付时间大于upop结算时间则返回TRUE
            if (payTimeNum > upopTime) {
                return true;
            } else {
                //当支付时间小于UPOP结算时间时，判断当前时间是否小于upop结算时间，如果是则返回true，反之则false
                if (nowNum < upopTime) {
                    return true;
                } else {
                    return false;
                }
            }
        } else {
            //当支付时间与当前时间不为同一天时，判断支付时间时候小于upop结算时间，若果是则返回false
            if (payTimeNum > upopTime) {
                //当支付时间大于upop时，取得upop的下一天为结算时间
                upopTime = upopTime + 1000 * 60 * 60 * 24;
                //如果当前时间小于upop结算时间，则返回true，反之则false
                if (nowNum < upopTime) {
                    return true;
                } else {
                    return false;
                }
            } else {
                return false;
            }
        }
    }

}
