package com.ruoyi.shop.api.controller;

import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.ruoyi.common.core.redis.CacheUtil;
import com.ruoyi.pay.sdk.dhjt.util.DhjtSignatureUtil;
import com.ruoyi.pay.sdk.easylink.enums.EasylinkMallPaymentStatus;
import com.ruoyi.pay.sdk.umf.util.HttpUtils;
import com.ruoyi.shop.common.constant.CacheKeyConstant;
import com.ruoyi.shop.common.enums.OrderStatusEnum;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.shop.handler.PayBackendHandler;
import com.ruoyi.shop.service.IShopOrderService;
import com.ruoyi.shop.utils.CommonUtils;
import com.ruoyi.system.service.ISysConfigService;
import io.swagger.annotations.Api;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.util.Map;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Api("UMS相关接口")
@ApiSort(17)
@Controller
@RequestMapping("/ums")
public class UmsController {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final IShopOrderService shopOrderService;
    private final PayBackendHandler payBackendHandler;
    private final ISysConfigService sysConfigService;

    @RequestMapping(value = "/backend")
    public void backend(HttpServletRequest request, HttpServletResponse response){
        logger.info("======================UmsController backend Begin======================");
        try{
            Map<String, String> requestMap = HttpUtils.buildRequestParameters(request.getParameterMap(), "UTF-8");
            logger.info("Request Parameters: " + requestMap);
            if (!requestMap.isEmpty()) {
                requestMap.entrySet().removeIf(entry -> entry.getValue().isEmpty());
                //1.验签
                String requestSign = requestMap.get("sign").toUpperCase();
                requestMap.remove("sign");
                String accessKey = sysConfigService.getConfigValueByConfigKey("dhjt.accessKey");
                String sign = DhjtSignatureUtil.generateSignature(requestMap, accessKey);
                if (requestSign.equals(sign)) {
                    logger.info("---签名正确");
                    if (requestMap.get("status").equals("TRADE_SUCCESS")) {
                        ShopOrder shopOrder = this.shopOrderService.getShopOrderByOutOrderId(requestMap.get("merOrderId"));
                        if (shopOrder != null && shopOrder.getStatus().equals(OrderStatusEnum.PENDING_PAYMENT.getCode())) {
                            shopOrder.setChannelTransAmount(new BigDecimal(requestMap.get("totalAmount")));
                            String queryId = requestMap.get("queryId");
                            if (queryId != null && !queryId.isEmpty()) {
                                shopOrder.setChannelOrderNo(queryId);
                            }
                            payBackendHandler.handle(shopOrder);
                        }
                    } else if (requestMap.get("status").equals("TRADE_REFUND")) {

                    }
                }
            }
        } catch (Exception e){
            logger.error(ExceptionUtils.getStackTrace(e));
        }
        logger.info("======================UmsController backend End========================");
        printData("SUCCESS", response);
    }

    private void printData(String data,HttpServletResponse resp) {
        PrintWriter out;
        try {
            out = resp.getWriter();
            out.print(data);
            out.flush();
            out.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @RequestMapping(value = "/frontend")
    public void frontend(HttpServletRequest request, HttpServletResponse response) {
        try {
            String url = CommonUtils.ipAdressUrl(request) + "/#/payFail?type=0";
            logger.info("======================UmsController frontend Begin======================");
            Map<String, String> requestMap = HttpUtils.buildRequestParameters(request.getParameterMap(), "UTF-8");
            logger.info("Request Parameters: " + requestMap);
            if (!requestMap.isEmpty()){
                requestMap.entrySet().removeIf(entry -> entry.getValue().isEmpty());
                //1.验签
                String requestSign = requestMap.get("sign").toUpperCase();
                requestMap.remove("sign");
                String accessKey = sysConfigService.getConfigValueByConfigKey("dhjt.accessKey");
                String sign = DhjtSignatureUtil.generateSignature(requestMap, accessKey);
                if (requestSign.equals(sign)) {
                    logger.info("---签名正确");
                    if (requestMap.get("status").equals("TRADE_SUCCESS")) {
                        ShopOrder order = shopOrderService.getShopOrderByOutOrderId(requestMap.get("merOrderId"));
                        if(order.getStatus().equals(OrderStatusEnum.CANCEL.getCode())){
                            url = CommonUtils.ipAdressUrl(request) + "/#/payFail?type=2&orderSn="+order.getOrderSn();
                        }else {
                            url = CommonUtils.ipAdressUrl(request) + "/#/paySuccess";
                        }
                        logger.info("---支付成功跳转地址"+url);
                    }
                }
            }
            response.setContentType("text/html;charset=utf-8");
            response.sendRedirect(url);
            logger.info("======================UmsController frontend End======================");
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            throw new RuntimeException(e);
        }
    }

}
