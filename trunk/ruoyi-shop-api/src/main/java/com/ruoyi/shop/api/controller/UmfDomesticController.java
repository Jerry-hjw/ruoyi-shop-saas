package com.ruoyi.shop.api.controller;

import com.alibaba.fastjson.JSON;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.ruoyi.common.constant.SystemConfigConstant;
import com.ruoyi.common.core.cache.SystemCacheManager;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.domain.model.ShopMemberModel;
import com.ruoyi.common.core.redis.CacheUtil;
import com.ruoyi.model.api.v1.Head;
import com.ruoyi.model.api.v1.request.ApiRequest;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.enums.LanguageEnum;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.pay.sdk.umf.config.UmfConfig;
import com.ruoyi.pay.sdk.umf.core.PlaceOrder;
import com.ruoyi.pay.sdk.umf.core.UmfApi;
import com.ruoyi.pay.sdk.umf.core.build.PaymentBuilder;
import com.ruoyi.pay.sdk.umf.enums.UmfLinkNameEnums;
import com.ruoyi.pay.sdk.umf.enums.UmfRetCodeEnum;
import com.ruoyi.pay.sdk.umf.enums.UmfTradeStateEnum;
import com.ruoyi.pay.sdk.umf.model.UmfToken;
import com.ruoyi.pay.sdk.umf.model.response.Response;
import com.ruoyi.pay.sdk.umf.model.response.*;
import com.ruoyi.pay.sdk.umf.util.*;
import com.ruoyi.pay.sdk.umfDomestic.model.callback.request.UmfDomesticPublicPayRetRequest;
import com.ruoyi.pay.sdk.umfDomestic.model.callback.request.UmfDomesticPublicPaymentNotifyRequest;
import com.ruoyi.pay.sdk.umfDomestic.model.callback.response.UmfDomesticPublicPaymentNotifyResponse;
import com.ruoyi.shop.builder.OrderBuilder;
import com.ruoyi.shop.common.constant.CacheKeyConstant;
import com.ruoyi.shop.common.enums.ApplyToCustomsEnum;
import com.ruoyi.shop.common.enums.OrderStatusEnum;
import com.ruoyi.shop.common.enums.PayTypeEnum;
import com.ruoyi.shop.common.enums.WarehouseTypeEnum;
import com.ruoyi.shop.domain.ShopKycInfo;
import com.ruoyi.shop.domain.ShopMember;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.shop.handler.PayBackendHandler;
import com.ruoyi.shop.model.api.request.body.umf.*;
import com.ruoyi.shop.model.api.response.body.umf.*;
import com.ruoyi.shop.model.common.SmsCodeModel;
import com.ruoyi.shop.service.IShopKycInfoService;
import com.ruoyi.shop.service.IShopMemberService;
import com.ruoyi.shop.service.IShopOrderService;
import com.ruoyi.shop.tools.UmfDomesticTools;
import com.ruoyi.shop.tools.UmfTokenTools;
import com.ruoyi.shop.tools.UmfTools;
import com.ruoyi.shop.tools.WxTools;
import com.ruoyi.shop.utils.CommonUtils;
import com.ruoyi.system.service.ISysConfigService;
import com.ruoyi.tx.service.ITxBankInfoService;
import com.umf.api.payments.*;
import com.umf.api.payments.enums.PaymentMethod;
import com.umf.base.util.RSAUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.cert.X509Certificate;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * 联动优势微信公众号国内支付接口
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Api("UMF相关接口")
@ApiSort(7)
@Controller
@RequestMapping("/umfDomestic")
public class UmfDomesticController extends BaseController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private IShopOrderService shopOrderService;

    @Autowired
    private ISysConfigService sysConfigService;

    @Autowired
    private UmfDomesticTools umfDomesticTools;

    @Autowired
    private PayBackendHandler payBackendHandler;


    /**
     * 公众号支付完成请求地址通知
     *
     */
    @RequestMapping("/publicPayRetUrl")
    public void publicPayRetUrl(HttpServletRequest request, HttpServletResponse response) throws Exception {
        logger.info("======================UmfDomesticController publicPayRetUrl Begin======================");
        logger.info("---------------request parameter:" + JSON.toJSONString(MapUtils.getParameterMap(request)));
        String json = GsonUtils.objectToJson(MapUtils.getParameterMap(request));
        logger.info("---------------request parameter:" + JSON.toJSONString(MapUtils.getParameterMap(request)));
        UmfDomesticPublicPayRetRequest publicPayRetRequest = GsonUtils.jsonToObject(json,UmfDomesticPublicPayRetRequest.class);
        logger.info("---------------request UmfDomesticPublicPayRetRequest:" + JSON.toJSONString(publicPayRetRequest));
        boolean isMoblie = CommonUtils.JudgeIsMoblie();
        String url;
        if(isMoblie){
            url = sysConfigService.getConfigValueByConfigKey("easyLink.pay.finish.h5.url");
        }else{
            url = sysConfigService.getConfigValueByConfigKey("easyLink.pay.finish.pc.url");
        }
        if(StringUtils.isEmpty(url)){
            url = CommonUtils.ipAdressUrl(request);
        }
        // 验证签名
        if (publicPayRetRequest == null || StringUtils.isEmpty(publicPayRetRequest.getOrderId())) {
            response.setContentType("text/html;charset=utf-8");
            response.sendRedirect(url + "/#/payFail");
            return;
        }
        ShopOrder shopOrder = shopOrderService.getShopOrderByOutOrderId(publicPayRetRequest.getOrderId());
        if(shopOrder == null){
            response.setContentType("text/html;charset=utf-8");
            response.sendRedirect(url + "/#/payFail");
            return;
        }
        if(isMoblie){
            url = sysConfigService.getConfigValueByConfigKey("easyLink.pay.finish.h5.url");
        }else{
            url = sysConfigService.getConfigValueByConfigKey("easyLink.pay.finish.pc.url");
        }
        if(org.apache.commons.lang3.StringUtils.isEmpty(url)){
            url = CommonUtils.ipAdressUrl(request);
        }
        response.setContentType("text/html;charset=utf-8");
        response.sendRedirect(url + "/#/paySuccess");
        logger.info("======================UmfDomesticController publicPayRetUrl End========================");
    }


    /**
     * 公众号支付完成结果通知回调地址
     *
     */
    @RequestMapping("/notifyUrl")
    public String notifyUrl(HttpServletRequest request, HttpServletResponse response) throws Exception {
        logger.info("======================UmfDomesticController notify Begin======================");
        logger.info("---------------request ParameterMap:" + JSON.toJSONString(MapUtils.getParameterMap(request)));
        logger.info("---------------request QueryString:" + JSON.toJSONString(request.getQueryString()));
        String json = GsonUtils.objectToJson(MapUtils.getParameterMap(request));
        UmfDomesticPublicPaymentNotifyRequest publicPaymentNotifyRequest = GsonUtils.jsonToObject(json,UmfDomesticPublicPaymentNotifyRequest.class);
        logger.info("---------------request UmfDomesticPublicPaymentNotifyResponse:" + JSON.toJSONString(publicPaymentNotifyRequest));
        // 验证签名
        if (publicPaymentNotifyRequest != null && publicPaymentNotifyRequest.isSuccess()) {
            ShopOrder shopOrder = shopOrderService.getShopOrderByOutOrderId(publicPaymentNotifyRequest.getOrderId());
            if(shopOrder == null){
                logger.info("can not found order by outOrderId : " + publicPaymentNotifyRequest.getOrderId());
                return umfDomesticTools.buildNotifyDataParserMap(request.getQueryString());
            }
            CacheUtil.getLock(CacheKeyConstant.ALTER_ORDER_FORM + shopOrder.getId());
            try {
                payBackendHandler.handle(shopOrder);
            }  finally {
                CacheUtil.unlock(CacheKeyConstant.ALTER_ORDER_FORM + shopOrder.getId());
            }
        }
        String  re = umfDomesticTools.buildNotifyDataParserMap(request.getQueryString());
        logger.info("---------------response parameter:" + re);
        logger.info("======================UmfDomesticController notify End========================");
        return re;
    }




}
