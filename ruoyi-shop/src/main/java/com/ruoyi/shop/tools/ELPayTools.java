package com.ruoyi.shop.tools;

import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.utils.uuid.IdUtils;
import com.ruoyi.pay.sdk.easylink.core.Cancel;
import com.ruoyi.pay.sdk.easylink.core.ElPay;
import com.ruoyi.pay.sdk.easylink.core.ElPayBuilder;
import com.ruoyi.pay.sdk.easylink.core.Refunds;
import com.ruoyi.pay.sdk.easylink.model.request.*;
import com.ruoyi.pay.sdk.easylink.model.response.*;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.shop.domain.ShopOrderReturnApply;
import com.ruoyi.shop.service.IShopOrderReturnApplyService;
import com.ruoyi.shop.utils.StringUtil;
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
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * @author ruoyi
 */
@Component
public class ELPayTools {

    public static final Logger logger = LoggerFactory.getLogger(ELPayTools.class);

    @Autowired
    private ISysConfigService sysConfigService;
    @Autowired
    @Qualifier("shopOrderRefundApplyService")
    private IShopOrderReturnApplyService shopOrderRefundApplyService;

    public AjaxResult pay(ShopOrder shopOrder, HttpServletRequest request) {
        ElPayRequest elPayRequest = new ElPayRequest();
        elPayRequest.setPin(sysConfigService.getConfigValueByConfigKey("easyLink.pin"));
        elPayRequest.setSecPin(sysConfigService.getConfigValueByConfigKey("easyLink.secPin"));
        elPayRequest.setChannel(sysConfigService.getConfigValueByConfigKey("easyLink.channel"));
        elPayRequest.setAccessKey(sysConfigService.getConfigValueByConfigKey("easyLink.accessKey"));
        elPayRequest.setOrderCreateTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(System.currentTimeMillis()));
        elPayRequest.setCustomerIp("__REDACTED_IP__");

        //实际支付金额
        elPayRequest.setAmount(shopOrder.getPayAmount().toString());
//        elPayRequest.setCallbackUrl("http://__REDACTED_IP__:8081/shop-app/order/elPayCallBack");
//        elPayRequest.setFrontendUrl("http://__REDACTED_IP__:8081/shop-app/order/elPayFrontend");
        elPayRequest.setCallbackUrl(sysConfigService.getConfigValueByConfigKey("easyLink.callbackUrl"));
        elPayRequest.setFrontendUrl(sysConfigService.getConfigValueByConfigKey("easyLink.frontendUrl"));
//        elPayRequest.setMerchantCardNumber("__REDACTED_BANK_CARD__");
        elPayRequest.setOrderId(shopOrder.getOrderSn() + "-" + RandomStringUtils.randomNumeric(3));
        //如果存在银行卡号，则加上银行卡号
        if (StringUtil.isNotEmpty(shopOrder.getBankAccount())) {
            elPayRequest.setMerchantCardNumber(shopOrder.getBankAccount());
        }
        shopOrder.setOutOrderId(elPayRequest.getOrderId());

        // 5.构建__REDACTED_BRAND__支付接口
        ElPay elPay = ElPayBuilder.newBuilder(elPayRequest.getAccessKey()).build();
        // 6.调用接口获取__REDACTED_BRAND__支付接口得到渠道支付信息
        ElPayResponse elPayResponse = elPay.pay().pay(sysConfigService.getConfigValueByConfigKey("easyLink.pay.url"),
                elPayRequest);
        logger.info("==============ElPay pay:" + JSON.toJSONString(elPayResponse));
        //保存支付渠道返回ID
        if (elPayResponse != null && StringUtils.isNotEmpty(elPayResponse.getPaymentId())) {
            shopOrder.setChannelOrderNo(elPayResponse.getPaymentId());
        }
        if (!"00".equals(elPayResponse.getRespCode())) {
            return AjaxResult.error(elPayResponse.getRespMsg());
        }
        String html = elPay.pay().buildPostHTML(elPayResponse, "UTF-8");
        logger.info("==============ElPay html:" + html);
        return AjaxResult.success(html);
    }

    public AjaxResult refund(ShopOrder shopOrder, String returnApplyId) {
        AjaxResult ajaxResult = AjaxResult.error();
        String accessKey = sysConfigService.getConfigValueByConfigKey("easyLink.accessKey");
        String url = sysConfigService.getConfigValueByConfigKey("easyLink.refund.url");
        ShopOrderReturnApply shopOrderReturnApply = shopOrderRefundApplyService.getById(returnApplyId);
        ElRefundRequest request = new ElRefundRequest();
        request.setCustomerIp("__REDACTED_IP__");
        request.setCallbackUrl(sysConfigService.getConfigValueByConfigKey("easyLink.refundCallBack.url"));
        request.setOrderId(IdUtils.fastSimpleUUID());
        request.setPaymentId(shopOrder.getChannelOrderNo());
        //退款金额（除运费以外的最后退款金额）
        BigDecimal refundAmount = BigDecimal.ZERO;
        refundAmount = refundAmount.add(shopOrderReturnApply.getReturnAmount());
        if (shopOrder.getIsReturnFreight() == 1) {
            refundAmount = refundAmount.add(shopOrder.getFreightAmount());
        }
        request.setAmount(refundAmount.toString());
        ElPay elPay = ElPayBuilder.newBuilder(accessKey).build();
        Refunds refund = elPay.refund();
        logger.info("==============ElPay request url: " + url);
        logger.info("==============ElPay request parameter:" + JSON.toJSONString(request));
        ElRefundResponse response = refund.refund(url, request);
        logger.info("==============ElPay response:" + JSON.toJSONString(response));
        //保存支付渠道返回ID
        if ("00".equals(response.getRespCode())) {
            shopOrder.setRefundMerReferenceId(request.getOrderId());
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
        String accessKey = sysConfigService.getConfigValueByConfigKey("easyLink.accessKey");
        String url = sysConfigService.getConfigValueByConfigKey("easyLink.cancel.url");
        ShopOrderReturnApply shopOrderReturnApply = shopOrderRefundApplyService.getById(returnApplyId);
        ElCancelRequest request = new ElCancelRequest();
        request.setCustomerIp("__REDACTED_IP__");
        request.setCallbackUrl(sysConfigService.getConfigValueByConfigKey("easyLink.refundCallBack.url"));
        String orderId = IdUtils.fastSimpleUUID();
        request.setPaymentId(shopOrder.getChannelOrderNo());
        //退款金额(撤销只能全额退款)
        ElPay elPay = ElPayBuilder.newBuilder(accessKey).build();
        Cancel cancel = elPay.cancel();
        logger.info("==============ElPay request url: " + url);
        logger.info("==============ElPay request parameter:" + JSON.toJSONString(request));
        ElCancelResponse response = cancel.cancel(url, request,orderId);
        logger.info("==============ElPay response:" + JSON.toJSONString(response));
        //保存支付渠道返回ID
        if ("00".equals(response.getRespCode())) {
            shopOrder.setRefundMerReferenceId(orderId);
            ajaxResult = AjaxResult.success();
        } else {
            return AjaxResult.error("渠道返回信息:" + response.getRespMsg());
        }
        return ajaxResult;
    }

    public ElPaymentQueryResponse payQuery(ShopOrder shopOrder) {
        String accessKey = sysConfigService.getConfigValueByConfigKey("easyLink.accessKey");
        String url = sysConfigService.getConfigValueByConfigKey("easyLink.pay.url");
        ElPaymentQueryRequest request = new ElPaymentQueryRequest();
        request.setOrderId(shopOrder.getOutOrderId());
        request.setSecPin(sysConfigService.getConfigValueByConfigKey("easyLink.secPin"));
        ElPay elPay = ElPayBuilder.newBuilder(accessKey).build();
        ElPaymentQueryResponse response = elPay.query().elPaymentInfoQuery(url, request);
        logger.info("==============ElPay payQuery:" + JSON.toJSONString(response));
        return response;
    }

    public ElQueryResponse query(ShopOrder shopOrder) {
        String accessKey = sysConfigService.getConfigValueByConfigKey("easyLink.accessKey");
        String url = sysConfigService.getConfigValueByConfigKey("easyLink.query.url");
        ElQueryRequest request = new ElQueryRequest(shopOrder.getChannelOrderNo());
        ElPay elPay = ElPayBuilder.newBuilder(accessKey).build();
        ElQueryResponse response = elPay.query().query(request, url);
        logger.info("==============ElPay query:" + JSON.toJSONString(response));
        return response;
    }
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
