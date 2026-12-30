package com.ruoyi.shop.tools;

import com.alibaba.fastjson.JSON;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.utils.uuid.IdUtils;
import com.ruoyi.pay.sdk.easylink.core.ElPay;
import com.ruoyi.pay.sdk.easylink.core.ElPayBuilder;
import com.ruoyi.pay.sdk.easylink.core.Refunds;
import com.ruoyi.pay.sdk.easylink.model.request.ElQueryRequest;
import com.ruoyi.pay.sdk.easylink.model.request.ElRefundRequest;
import com.ruoyi.pay.sdk.easylink.model.response.ElQueryResponse;
import com.ruoyi.pay.sdk.easylink.model.response.ElRefundResponse;
import com.ruoyi.pay.sdk.uepay.core.UePayBuilder;
import com.ruoyi.pay.sdk.uepay.model.enums.UePayRequestTypeEnum;
import com.ruoyi.pay.sdk.uepay.model.enums.UePayTradeStateEnum;
import com.ruoyi.pay.sdk.uepay.model.request.UeCommonRequest;
import com.ruoyi.pay.sdk.uepay.model.request.UePayRequest;
import com.ruoyi.pay.sdk.uepay.model.request.UeQueryRequest;
import com.ruoyi.pay.sdk.uepay.model.request.UeRefundRequest;
import com.ruoyi.pay.sdk.uepay.model.response.UeCommonResponse;
import com.ruoyi.pay.sdk.uepay.model.response.UePayResponse;
import com.ruoyi.pay.sdk.uepay.model.response.UeQueryResponse;
import com.ruoyi.pay.sdk.uepay.model.response.UeRefunResponse;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.shop.domain.ShopOrderReturnApply;
import com.ruoyi.shop.service.IShopOrderReturnApplyService;
import com.ruoyi.system.service.ISysConfigService;
import org.apache.commons.lang3.RandomStringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;

@Component
public class UePayTools {
    private Logger logger = LoggerFactory.getLogger(this.getClass());
    @Autowired
    private ISysConfigService sysConfigService;
    @Autowired
    @Qualifier("shopOrderRefundApplyService")
    private IShopOrderReturnApplyService shopOrderRefundApplyService;

    public AjaxResult pay(ShopOrder shopOrder, String openId) {
        UePayRequest payRequest = new UePayRequest();
        BigDecimal amount = shopOrder.getPayAmount().multiply(new BigDecimal(sysConfigService.getConfigValueByConfigKey("uepay.exchangeRate"))).setScale(2, RoundingMode.HALF_UP);
        payRequest.setAmt(amount.multiply(new BigDecimal(100)).toString());
        payRequest.setBody("酒微仓订单-"+shopOrder.getOrderSn());
        payRequest.setPayMethod("wx");
        payRequest.setNotifyUrl(sysConfigService.getConfigValueByConfigKey("uepay.callbackUrl"));
        payRequest.setOpenid(openId);
        payRequest.setOrderNo(shopOrder.getOrderSn() + "-" + RandomStringUtils.randomNumeric(3));
        payRequest.setSpbillCreateIp(sysConfigService.getConfigValueByConfigKey("uepay.serverIp"));
//        payRequest.setDetail("Detail");
//        payRequest.setAttach("Attach");

        UeCommonRequest request = new UeCommonRequest();
        request.setRequestType(UePayRequestTypeEnum.JSAPI.getCode());
        request.setAppSource("2");
        request.setAppVersion("1.3");
        request.setMerchantNo(sysConfigService.getConfigValueByConfigKey("uepay.merchantNum"));
        request.setTradeType("JSAPI");
        request.setArguments(payRequest);
        shopOrder.setOutOrderId(payRequest.getOrderNo());

        UePayBuilder builder = UePayBuilder.newBuilder(sysConfigService.getConfigValueByConfigKey("uepay.accessKey"));
        UeCommonResponse response = builder.build().pay().payWx(request, sysConfigService.getConfigValueByConfigKey("uepay.payUrl"));

        logger.info("==============Uepay pay:" + JSON.toJSONString(response));
        if (response != null) {
            if (response.getResult().equals("true")) {
                UePayResponse payResponse = (UePayResponse)response.getResultObj();
                shopOrder.setChannelOrderNo(payResponse.getTranNo());
                return AjaxResult.success(response.getResults());
            } else {
                return AjaxResult.error(Constants.ERROR_MESSAGE_CODE, response.getMessage());
            }
        }else {
            return AjaxResult.error("系统错误");
        }
    }

    public AjaxResult refund(ShopOrder shopOrder, String returnApplyId) {
        ShopOrderReturnApply shopOrderReturnApply = shopOrderRefundApplyService.getById(returnApplyId);

        UeRefundRequest refundRequest = new UeRefundRequest();
        refundRequest.setRefundOrderNo(IdUtils.fastSimpleUUID());
        refundRequest.setTranNo(shopOrder.getChannelOrderNo());
        BigDecimal refundAmount = BigDecimal.ZERO;
        refundAmount = refundAmount.add(shopOrderReturnApply.getReturnAmount());
        if (shopOrder.getIsReturnFreight() == 1) {
            refundAmount = refundAmount.add(shopOrder.getFreightAmount());
        }
        refundAmount = refundAmount.multiply(new BigDecimal(sysConfigService.getConfigValueByConfigKey("uepay.exchangeRate"))).setScale(2, RoundingMode.HALF_UP);
        refundRequest.setRefundAmt(refundAmount.multiply(new BigDecimal(100)).toString());
        refundRequest.setPayMethod("wx");
        refundRequest.setNotifyUrl(sysConfigService.getConfigValueByConfigKey("uepay.callbackUrl"));

        UeCommonRequest request = new UeCommonRequest();
        request.setRequestType(UePayRequestTypeEnum.REFUND.getCode());
        request.setAppSource("2");
        request.setAppVersion("1.3");
        request.setMerchantNo(sysConfigService.getConfigValueByConfigKey("uepay.merchantNum"));
        request.setTradeType("JSAPI");
        request.setArguments(refundRequest);

        UePayBuilder builder = UePayBuilder.newBuilder(sysConfigService.getConfigValueByConfigKey("uepay.accessKey"));
        UeCommonResponse response = builder.build().refund().refund(request, sysConfigService.getConfigValueByConfigKey("uepay.payUrl"));

        logger.info("==============Uepay refund:" + JSON.toJSONString(response));
        if (response != null) {
            if (response.getResult().equals("true")) {
                UeRefunResponse refundResponse = (UeRefunResponse) response.getResultObj();
                if(refundResponse.getTradeState().equals(UePayTradeStateEnum.REFUNDYES.getCode())){
                    return AjaxResult.success(refundResponse);
                }else{
                    return AjaxResult.error(Constants.ERROR_MESSAGE_CODE,response.getMessage());
                }
            } else {
                return AjaxResult.error(Constants.ERROR_MESSAGE_CODE, response.getMessage());
            }
        }else {
            return AjaxResult.error("系统错误");
        }
    }

    public AjaxResult query(ShopOrder shopOrder) {
        UeQueryRequest queryRequest = new UeQueryRequest();
        queryRequest.setTranNo(shopOrder.getChannelOrderNo());

        UeCommonRequest request = new UeCommonRequest();
        request.setRequestType(UePayRequestTypeEnum.QUERY.getCode());
        request.setAppSource("2");
        request.setAppVersion("1.3");
        request.setMerchantNo(sysConfigService.getConfigValueByConfigKey("uepay.merchantNum"));
        request.setTradeType("JSAPI");
        request.setArguments(queryRequest);

        UePayBuilder builder = UePayBuilder.newBuilder(sysConfigService.getConfigValueByConfigKey("uepay.accessKey"));
        UeCommonResponse response = builder.build().query().query(request, sysConfigService.getConfigValueByConfigKey("uepay.payUrl"));

        logger.info("==============Uepay query:" + JSON.toJSONString(response));
        if (response != null) {
            if (response.getResult().equals("true")) {
                UeQueryResponse queryResponse = (UeQueryResponse) response.getResultObj();
                if(queryResponse.getTradeState().equals("SUCCESS")){
                    return AjaxResult.success();
                }else {
                    return AjaxResult.error("支付失败");
                }
            } else {
                return AjaxResult.error(Constants.ERROR_MESSAGE_CODE,response.getMessage());
            }
        }else {
            return AjaxResult.error("系统错误");
        }
    }

    public AjaxResult queryRefund(ShopOrder shopOrder) {
        UeQueryRequest queryRequest = new UeQueryRequest();
        queryRequest.setTranNo(shopOrder.getChannelOrderNo());

        UeCommonRequest request = new UeCommonRequest();
        request.setRequestType(UePayRequestTypeEnum.QUERY.getCode());
        request.setAppSource("2");
        request.setAppVersion("1.3");
        request.setMerchantNo(sysConfigService.getConfigValueByConfigKey("uepay.merchantNum"));
        request.setTradeType("JSAPI");
        request.setArguments(queryRequest);

        UePayBuilder builder = UePayBuilder.newBuilder(sysConfigService.getConfigValueByConfigKey("uepay.accessKey"));
        UeCommonResponse response = builder.build().query().query(request, sysConfigService.getConfigValueByConfigKey("uepay.payUrl"));

        logger.info("==============Uepay query Refund:" + JSON.toJSONString(response));
        if (response != null) {
            if (response.getResult().equals("true")) {
                UeQueryResponse queryResponse = (UeQueryResponse) response.getResultObj();
                if(queryResponse.getTradeState().equals("REFUNDYES")){
                    return AjaxResult.success();
                }else if(queryResponse.getTradeState().equals("REFUND")){
                    return AjaxResult.error(Constants.ERROR_MESSAGE_CODE,"退款处理中");
                }else if(queryResponse.getTradeState().equals("REFUNDNO")){
                    return AjaxResult.error(Constants.ERROR_MESSAGE_CODE,"退款被驳回");
                }else if(queryResponse.getTradeState().equals("BACKOUT")){
                    return AjaxResult.error(Constants.ERROR_MESSAGE_CODE,"交易已被撤销");
                }else if(queryResponse.getTradeState().equals("PAYERROR")){
                    return AjaxResult.error(Constants.ERROR_MESSAGE_CODE,"交易失败，无需退款");
                }else if(queryResponse.getTradeState().equals("USERPAYING")){
                    return AjaxResult.error(Constants.ERROR_MESSAGE_CODE,"用户支付，请在支付完成后再退款");
                }else if(queryResponse.getTradeState().equals("SUCCESS")){
                    return AjaxResult.error(Constants.ERROR_MESSAGE_CODE,"暂未退款");
                }else {
                    return AjaxResult.error(Constants.ERROR_MESSAGE_CODE,"退款失败");
                }
            } else {
                return AjaxResult.error(Constants.ERROR_MESSAGE_CODE,response.getMessage());
            }
        }else {
            return AjaxResult.error("系统错误");
        }
    }

}
