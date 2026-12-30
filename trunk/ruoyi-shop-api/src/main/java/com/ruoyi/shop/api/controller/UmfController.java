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
import com.ruoyi.pay.sdk.umf.util.GsonUtils;
import com.ruoyi.pay.sdk.umf.util.HttpUtils;
import com.ruoyi.pay.sdk.umf.util.SignUtils;
import com.ruoyi.pay.sdk.umf.util.UmfUrlUtils;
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
import com.ruoyi.shop.tools.UmfTokenTools;
import com.ruoyi.shop.tools.WxTools;
import com.ruoyi.shop.utils.CommonUtils;
import com.ruoyi.system.service.ISysConfigService;
import com.umf.api.payments.*;
import com.umf.api.payments.enums.PaymentMethod;
import com.umf.base.util.RSAUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang.StringUtils;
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
import java.util.Objects;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Api("UMF相关接口")
@ApiSort(7)
@Controller
@RequestMapping("/umf")
public class UmfController extends BaseController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final UmfConfig umfConfig;

    private final PlaceOrder umfPlaceOrder;

    private final OauthRequest oauthRequest;

    private final UmfApi umfApi;

    private final OrderBuilder orderBuilder;

    private final IShopOrderService shopOrderService;

    private final PayBackendHandler payBackendHandler;

//    private final UmfTools umfTools;

    private final UmfTokenTools umfTokenTools;

    private final SystemCacheManager systemCacheManager;

    private final ISysConfigService sysConfigService;

    private final PlaceOrder placeOrder;

    private final IShopMemberService shopMemberService;

    private final WxTools wxTools;

    private final X509Certificate umfX509Certificate;

    private final IShopKycInfoService shopKycInfoService;

//    private final ITxBankInfoService txBankInfoService;


    /**
     * 联动银行卡支付页面数据
     *
     * @param apiRequest
     * @param request
     * @return
     */
    @ResponseBody
    @ApiOperation(value = "联动银行卡支付页面数据", notes = "联动银行卡支付页面数据", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getUmfPayment", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetUmfPaymentResponseBody> getUmfPayment(@RequestBody ApiRequest<GetUmfPaymentRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetUmfPaymentResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------UmfController getUmfPayment Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetUmfPaymentResponseBody responseBody = new GetUmfPaymentResponseBody();

            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            // 2. 根據 type language 獲取內容
            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser == null|| loginUser.getShopMemberModel() == null) {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }

            ShopMemberModel memberModel = loginUser.getShopMemberModel();
            ShopOrder shopOrder = null;
            if(apiRequest.getBody().getId()!=null){
                 shopOrder = shopOrderService.getById(apiRequest.getBody().getId());
            }
            //获取银行卡信息
            getKycModel(shopOrder,responseBody,apiRequest.getBody(),memberModel.getId());
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetUmfPaymentResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetUmfPaymentResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------UmfController getUmfPayment End---------------");
        }
        return apiResponse;
    }

    public void getKycModel(ShopOrder shopOrder,GetUmfPaymentResponseBody responseBody,GetUmfPaymentRequestBody requestBody,Long memberId){
        ShopMember shopMember = shopMemberService.getById(memberId);
        KycModel kycModel = new KycModel();
        if(requestBody.getId() == null){
            kycModel = systemCacheManager.getCacheObject(CacheKeyConstant.KYC_PAY+memberId.toString());
            shopOrder = shopOrderService.getById(kycModel.getOrderId());
        }
        kycModel.setOrderId(shopOrder.getId());
        kycModel.setWarehouseType(shopOrder.getWarehouseType());
        ShopKycInfo shopKycInfo;
        if(requestBody.getKycId() != null){
            shopKycInfo = shopKycInfoService.getById(requestBody.getKycId());
        }else if(requestBody.getKycId() == null && kycModel.getId() != null){
            shopKycInfo = shopKycInfoService.getById(kycModel.getId());
        }else{
            shopKycInfo = shopKycInfoService.getAddressDefault(shopOrder.getMemberId());
        }
        if(shopKycInfo != null){
            if((PayTypeEnum.UMF_BANK_CARD.getCode().equals(requestBody.getPayType()) && shopKycInfo.getBankType().equals(0))
            || PayTypeEnum.EASYLINK.getCode().equals(requestBody.getPayType())){
                BeanUtils.copyProperties(shopKycInfo,kycModel);
            }
        }
        kycModel.setCardSize(shopKycInfoService.cardSizeByMemberId(shopMember.getId()));
        kycModel.setCardType(shopMember.getCardType());
        kycModel.setCardNumber(shopMember.getCardNumber());
        kycModel.setRealName(shopMember.getRealName());
        systemCacheManager.setCacheObject(CacheKeyConstant.KYC_PAY+memberId.toString(),kycModel);
        responseBody.setKycModel(kycModel);
        responseBody.setId(shopOrder.getId());
        responseBody.setCreateTime(shopOrder.getCreateTime());
        responseBody.setOrderSn(shopOrder.getOrderSn());
        BigDecimal payAmount = shopOrder.getTotalAmount().add(shopOrder.getTax()).add(shopOrder.getFreightAmount())
                .subtract(shopOrder.getCouponAmount())
                .subtract(shopOrder.getMemberDiscountAmount())
                .subtract(shopOrder.getIntegrationAmount())
                .subtract(shopOrder.getShippingCouponAmount());
        responseBody.setPayAmount(payAmount);
        responseBody.setChargeAmount(shopOrder.getChargeAmount());
//        responseBody.setBankListJson(umfTools.getBankListJson());
    }

    /**
     * 点击发送短信验证码
     *
     * @param apiRequest
     * @param request
     * @return
     */
    @ResponseBody
    @ApiOperation(value = "点击发送短信验证码", notes = "点击发送短信验证码", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/sendUmfSmsCode", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public synchronized ApiResponse<SendUmfSmsCodeResponseBody> sendUmfSmsCode(@RequestBody ApiRequest<SendUmfSmsCodeRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<SendUmfSmsCodeResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------UmfController sendUmfSmsCode Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            SendUmfSmsCodeResponseBody responseBody = new SendUmfSmsCodeResponseBody();

            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            SendUmfSmsCodeRequestBody requestBody = apiRequest.getBody();

            // 2. 根據 type language 獲取內容
            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser == null|| loginUser.getShopMemberModel() == null) {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            //3.检查订单是否已超时
            ShopOrder shopOrder = shopOrderService.getById(requestBody.getId());
            if(!OrderStatusEnum.PENDING_PAYMENT.getCode().equals(shopOrder.getStatus())){
                apiResponse.setHead(Head.buildVerifyFailResponseHead(apiRequest.getHead().getRequestId(),"该订单已超时取消"));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            //4.通过手机号获取缓存信息验证是否超过时间间隔发送短信验证码
            SmsCodeModel smsCodeModel = systemCacheManager.getCacheObject(apiRequest.getBody().getMobile());
            if(smsCodeModel != null){
                String time = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.SMS_CODE_RE_OBTAIN_TIME_INTERVAL);
                if(org.apache.commons.lang3.StringUtils.isEmpty(time)){
                    time = "60";
                }
                if(DateUtils.addSeconds(smsCodeModel.getSendTime(),Integer.parseInt(time)).compareTo(new Date()) > 0){
                    apiResponse.setHead(Head.buildVerifyFailResponseHead(apiRequest.getHead().getRequestId(),"短信验证码时间间隔为" + time + "s"));
                    apiResponse.setBody(responseBody);
                    return apiResponse;
                }
            }
            //5.判断是否已经向联动下单，并且与上个选择的银行相同， 则直接发送验证码
            umfApi.setUmfToken(umfTokenTools.getUmfToken());
            placeOrder.setUmfToken(umfTokenTools.getUmfToken());
            // 判断是否已经向联动下单，并且与上个选择的银行相同， 则直接发送验证码
//            if (shopOrder.getOutOrderId() != null && PayTypeEnum.UMF_BANK_CARD.getCode().equals(shopOrder.getPayType()) &&
//                    smsCodeModel != null && smsCodeModel.getPrevBank() != null && smsCodeModel.getPrevBank().equals(requestBody.getBank())) {
//                Payment payment = PaymentBuilder.ofSmsVerify(requestBody.getBankType(), requestBody.getBankCard(), requestBody.getCitizenIdNumber(), requestBody.getPayerName(), requestBody.getMobile(),requestBody.getValidDate(),requestBody.getCvv2()).build();
//                payment.setId(shopOrder.getOutOrderId());
//                PlaceOrderResponse response = placeOrder.smsVerify(payment);
//                if (response.isSuccess()) {
//                    // 记录验证码发送时间
//                    smsCodeModel.setSendTime(new Date(System.currentTimeMillis()));
//                    apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
//                    apiResponse.setBody(responseBody);
//                    return apiResponse;
//                }
//                if (!UmfRetCodeEnum.CODE_00060700.getCode().equals(response.getRetCode())) {
//                    apiResponse.setHead(Head.buildVerifyFailResponseHead(apiRequest.getHead().getRequestId(),response.getRetMsg()));
//                    apiResponse.setBody(responseBody);
//                    return apiResponse;
//                }
//                if (!UmfRetCodeEnum.CODE_00200086.getCode().equals(response.getRetCode())) {
//                    apiResponse.setHead(Head.buildVerifyFailResponseHead(apiRequest.getHead().getRequestId(),UmfRetCodeEnum.CODE_00200086.getTips()));
//                    apiResponse.setBody(responseBody);
//                    return apiResponse;
//                }
//                // 数据检测未通过, 重新下单
//            }
            //6.未下单，则构架下单请下单， 再发送验证码
            Order order = orderBuilder.buildApplyCustoms(shopOrder);
            RiskInfo riskInfo = new RiskInfo();
            riskInfo.setB0002("02");
            PaymentBuilder paymentBuilder = PaymentBuilder.ofBankType(requestBody.getBankType(), requestBody.getMobile(), requestBody.getBank(), order, umfConfig.getBackendUrl(), umfConfig.getFrontendUrl(), riskInfo);
            Payment payment = paymentBuilder.build();
            PlaceOrderResponse response = placeOrder.placeOrderByBankCard(payment);
            if (!response.isSuccess()) {
                logger.error(response.getRetMsg());
                apiResponse.setHead(Head.buildVerifyFailResponseHead(apiRequest.getHead().getRequestId(),response.getRetMsg()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            smsCodeModel = new SmsCodeModel();
            smsCodeModel.setPrevBank(requestBody.getBank());
            // 成功, 更新订单信息d
            shopOrder.setOutOrderId(response.getPaymentId());
            shopOrder.setApplyToCustomsState(ApplyToCustomsEnum.NOT_APPLY_TO_CUSTOMS.getCode());
            shopOrder.setInitalRequest(response.getOriginRequest());
            shopOrder.setInitalResponse(response.getOriginResponse());
            shopOrder.setPayType(PayTypeEnum.UMF_BANK_CARD.getCode());
//            shopOrder.setTruePayType(TruePayTypeEnum.CODE_35.getCode());
            shopOrder.setSubOrderId(order.getSubOrders().get(0).getMerSubReferenceId());
            shopOrder.setMerReferenceId(order.getMerReferenceId());
            this.shopOrderService.updateById(shopOrder);
            // 发送短信验证码
            // consignee 支付人名称
            payment = PaymentBuilder.ofSmsVerify(requestBody.getBankType(), requestBody.getBankCard(), requestBody.getCitizenIdNumber(), requestBody.getPayerName(), requestBody.getMobile(),requestBody.getValidDate(),requestBody.getCvv2()).build();
            payment.setId(shopOrder.getOutOrderId());
            response = placeOrder.smsVerify(payment);
            if (!response.isSuccess()) {
                logger.error(response.getRetMsg());
                apiResponse.setHead(Head.buildVerifyFailResponseHead(apiRequest.getHead().getRequestId(),response.getRetMsg()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            smsCodeModel.setSendTime(new Date(System.currentTimeMillis()));
            systemCacheManager.setCacheObject(apiRequest.getBody().getMobile(),smsCodeModel);
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new SendUmfSmsCodeResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new SendUmfSmsCodeResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------UmfController sendUmfSmsCode End---------------");
        }
        return apiResponse;
    }

    /**
     * 联动银行卡支付确认支付
     *
     * @param apiRequest
     * @param request
     * @return
     */
    @ResponseBody
    @ApiOperation(value = "联动银行卡支付确认支付", notes = "联动银行卡支付确认支付", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/umfExecutePayment", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public synchronized ApiResponse<UmfExecutePaymentResponseBody> umfExecutePayment(@RequestBody ApiRequest<UmfExecutePaymentRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<UmfExecutePaymentResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------UmfController umfExecutePayment Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            UmfExecutePaymentResponseBody responseBody = new UmfExecutePaymentResponseBody();
            UmfExecutePaymentRequestBody requestBody = apiRequest.getBody();
            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            // 2. 根據 type language 獲取內容
            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser == null|| loginUser.getShopMemberModel() == null) {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            ShopMemberModel memberModel = loginUser.getShopMemberModel();
            ShopOrder shopOrder = this.shopOrderService.getById(requestBody.getId());
            if(shopOrder == null){
                apiResponse.setHead(Head.buildVerifyFailResponseHead(apiRequest.getHead().getRequestId(),"该订单不存在"));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            umfApi.setUmfToken(umfTokenTools.getUmfToken());
            placeOrder.setUmfToken(umfTokenTools.getUmfToken());
            Payment payment = PaymentBuilder.ofExecute(requestBody.getBankType(), requestBody.getBank(), requestBody.getBankCard(), requestBody.getCitizenIdNumber(), requestBody.getPayerName(), requestBody.getMobile(), requestBody.getSmsCode(),requestBody.getValidDate(),requestBody.getCvv2()).build();
            payment.setId(shopOrder.getOutOrderId());
            PlaceOrderResponse response = umfApi.getPlaceOrder().execute(payment);
            if (!response.isSuccess()) {
                // 如果这里也是数据检测不同过，那么这个是验证码错误
                if (UmfRetCodeEnum.CODE_00060700.getCode().equals(response.getRetCode()) || UmfRetCodeEnum.CODE_00200083.getCode().equals(response.getRetCode())) {
                    apiResponse.setHead(Head.buildVerifyFailResponseHead(apiRequest.getHead().getRequestId(),"验证码错误"));
                    apiResponse.setBody(responseBody);
                    return apiResponse;
                }
                apiResponse.setHead(Head.buildVerifyFailResponseHead(apiRequest.getHead().getRequestId(),response.getRetMsg()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            responseBody.setOrderSn(shopOrder.getOrderSn());
            responseBody.setOutOrderId(shopOrder.getOutOrderId());
            KycModel kycModel = systemCacheManager.getCacheObject(CacheKeyConstant.KYC_PAY+memberModel.getId().toString());
            if(kycModel != null && kycModel.getId() != null){
                ShopKycInfo shopKycInfo = shopKycInfoService.getById(kycModel.getId());
                shopOrder.setBankType(shopKycInfo.getBankType());
                shopOrder.setBankAccount(shopKycInfo.getBankAccount());
                shopOrder.setShopKycInfoId(shopKycInfo.getId());
                shopOrderService.updateById(shopOrder);
            }
            systemCacheManager.deleteObject(CacheKeyConstant.KYC_PAY+memberModel.getId().toString());

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new UmfExecutePaymentResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new UmfExecutePaymentResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------UmfController umfExecutePayment End---------------");
        }
        return apiResponse;
    }

    @RequestMapping(value = "/h5pay/{id}")
    public void h5pay(HttpServletRequest request, HttpServletResponse response,@PathVariable("id") Long id) {
        AccessToken accessToken = GsonUtils.jsonToObject(HttpUtils.doPost(UmfUrlUtils.getOauthAuthorize(), GsonUtils.objectToJson(oauthRequest)), AccessToken.class);
        logger.info("umf access token: " + Objects.requireNonNull(accessToken).getAccessToken());
        UmfToken umfToken = this.umfTokenTools.getUmfToken();
        umfPlaceOrder.setUmfToken(umfToken);
        ShopOrder shopOrder = shopOrderService.getById(id);
        if(shopOrder == null){
            return;
        }
        // 获取微信openId
        String url = UmfUrlUtils.getWeChatOpenId(umfConfig.getNotifyWxUrl() + "?order_id=" + shopOrder.getOrderSn());
        String result = HttpUtils.doGet(url, umfPlaceOrder.getUmfToken().getToken());

        Response resultResponse = GsonUtils.jsonToObject(result, Response.class);
        assert resultResponse != null;
        String link = resultResponse.getLinkHref(UmfLinkNameEnums.WE_CHAT);
        HttpUtils.sendRedirect(response, link);
    }

    @RequestMapping(value = "/cashDesk/{id}")
    public void cashDesk(HttpServletRequest request, HttpServletResponse response, @PathVariable("id") Long id) {
        AccessToken accessToken = GsonUtils.jsonToObject(HttpUtils.doPost(UmfUrlUtils.getOauthAuthorize(), GsonUtils.objectToJson(oauthRequest)), AccessToken.class);
        logger.info("umf access token: " + Objects.requireNonNull(accessToken).getAccessToken());
        // 风险信息
        RiskInfo riskInfo = new RiskInfo();
        // trans_type, 01 : 充值, 02 : 消费
        riskInfo.setB0002("02");
        this.umfTokenTools.getUmfToken();

        UmfToken umfToken = this.umfTokenTools.getUmfToken();
        umfPlaceOrder.setUmfToken(umfToken);

        // Order 对象
        Order order = orderBuilder.buildNotApplyCustoms(shopOrderService.getById(id));
        // 收银台下单
        PlaceOrderResponse placeOrderResponse = this.umfApi.getPlaceOrder().placeOrderByCashierDesk(order, umfConfig.getBackendUrl(), umfConfig.getFrontendUrl(), riskInfo);
        // 从 orderResponse 获取收银台地址
        Link link = placeOrderResponse.getLink(UmfLinkNameEnums.UPAY);
        HttpUtils.sendRedirect(response, link.getHref());
    }

    @RequestMapping(value = "/backend")
    public String backend(@RequestHeader(value = "Signature") String signature, @RequestBody String json) {
        if (StringUtils.isEmpty(json)) {
            return "ERROR";
        }
        logger.info("======================UmfController backend Begin======================");
        logger.info("Request Parameters: " + json);
        PaymentNotifyResponse response = GsonUtils.jsonToObject(json, PaymentNotifyResponse.class);
        if (response != null && response.isSuccess()) {
            boolean result = RSAUtils.verifySign(umfApi.getX509Certificate(), json.getBytes(), Base64.decodeBase64(signature.getBytes(StandardCharsets.UTF_8)));
            logger.info("verify sign:" + result);
            ShopOrder shopOrder = this.shopOrderService.getShopOrderByOutOrderId(response.getPaymentId());
//            CacheUtil.getLock(CacheKeyConstant.ALTER_ORDER_FORM + shopOrder.getId());
//            try {
                shopOrder.setChannelTransAmount(new BigDecimal(response.getPayment().getOrder().getAmount().getTotal()));
                // 如果该订单状态为已付款, 说明重复通知了, 直接返回
                if (shopOrder.getStatus() >= OrderStatusEnum.PAYMENTED.getCode()) {
                    return "SUCCESS";
                }
                if (response.getPayment().getOrder().getSubOrders() != null && !response.getPayment().getOrder().getSubOrders().isEmpty()) {
                    shopOrder.setChannelOrderNo(response.getPayment().getOrder().getSubOrders().get(0).getSubCustomsTrace());
                }
                if(PaymentMethod.NOT_APPLICABLE.equals(response.getPayment().getPayer().getPaymentMethod())) {
                    shopOrder.setPayType(PayTypeEnum.UMF_DESK.getCode());
                }else if(PaymentMethod.CREDIT_CARD.equals(response.getPayment().getPayer().getPaymentMethod()) || PaymentMethod.DEBIT_CARD.equals(response.getPayment().getPayer().getPaymentMethod())){
                    shopOrder.setPayType(PayTypeEnum.UMF_BANK_CARD.getCode());
                }
                // 处理计算利润等订单信息
                this.payBackendHandler.handle(shopOrder);
//            } finally {
////                CacheUtil.unlock(CacheKeyConstant.ALTER_ORDER_FORM + shopOrder.getId());
//            }
        }
        logger.info("======================UmfController backend End========================");
        return "SUCCESS";
    }

    @RequestMapping(value = "/frontend")
    public void frontend(HttpServletRequest request,HttpServletResponse response) {
        try {
            logger.info("======================UmfController frontend Begin======================");
            Map<String, String> requestMap = HttpUtils.buildRequestParameters(request.getParameterMap(), "UTF-8");
            logger.info("Request Parameters: " + requestMap);
            // 交易状态
            String tradeState = requestMap.get("trade_state");
            if (UmfTradeStateEnum.TRADE_SUCCESS.toString().equals(tradeState)) {
                String orderId = requestMap.get("order_id");
                if (StringUtils.isEmpty(orderId)) {
                    throw new RuntimeException("服务器错误");
                }            }
            // boolean result = umfApi.getPlaceOrder().verifySignature(requestMap.get("sign"), requestMap.toString());
            // 验证签名信息是否正确
            // elPay.nofity().frontend(elPayFrontendRequest);

            logger.info("======================UmfController frontend End======================");
            response.setContentType("text/html;charset=utf-8");
            response.sendRedirect(CommonUtils.ipAdressUrl(request) + "/#/paySuccess");
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            throw new RuntimeException(e);
        }
    }

    @RequestMapping(value = "/wechatNotifyUrl")
    public void wechatNotifyUrl(HttpServletRequest request,HttpServletResponse response){
        try {
            logger.info("======================UmfController wechatNotifyUrl Begin======================");
            Map<String, String> requestMap = HttpUtils.buildRequestParameters(request.getParameterMap(), "UTF-8");
            logger.info("Request Parameters: " + requestMap);
            Map<String, String> params = CommonUtils.getRequestParams(request);
            String openId = params.get("open_id");
            Map<String,Object> map = new HashMap<>();
//		String code = params.get("code");
            ShopOrder shopOrder = this.shopOrderService.getByOrderSn(params.get("order_id"));
            ShopMember shopMember = shopMemberService.getById(shopOrder.getMemberId());

            if (shopOrder == null) {
                logger.info("message","该订单不存在");
                response.sendRedirect(CommonUtils.ipAdressUrl(request) + "/#/payFail");
                return;
            }
            if (StringUtils.isEmpty(openId)) {
                map.put("message","openid 为空");
                map.put("code","500");
                systemCacheManager.setCacheObject(CacheKeyConstant.ORDER_WX + shopMember.getId().toString(),map);
                response.setContentType("text/html;charset=utf-8");
                response.sendRedirect(CommonUtils.ipAdressUrl(request) + "/#/umfWechatPay");
                return;
            }
            if (shopOrder.getStatus().equals(OrderStatusEnum.CANCEL.getCode())) {
                map.put("message","该订单已取消");
                map.put("code","500");
                systemCacheManager.setCacheObject(CacheKeyConstant.ORDER_WX + shopMember.getId().toString(),map);
                response.setContentType("text/html;charset=utf-8");
                response.sendRedirect(CommonUtils.ipAdressUrl(request) + "/#/umfWechatPay");
                return;
            }
            if (shopOrder.getStatus().equals(OrderStatusEnum.PAYMENTED.getCode())) {
                map.put("message","该订单已支付成功");
                map.put("code","500");
                systemCacheManager.setCacheObject(CacheKeyConstant.ORDER_WX + shopMember.getId().toString(),map);
                response.setContentType("text/html;charset=utf-8");
                response.sendRedirect(CommonUtils.ipAdressUrl(request) + "/#/umfWechatPay");
                return;
            }
            // gotoPay 为 true, 则是微信重复请求
//        if (shopOrder.isGotoPay()) {
//            throw new BizException("重复请求");
//        }
            // gotoPay 不为 true, 代表是用户从支付页面进来的
//        orderForm.setGotoPay(Boolean.TRUE);
            // 更新订单状态，避免微信重复请求导致 Order 与 SubOrder id 被覆盖
//        this.orderFormService.update(orderForm);

            // 构建下单参数
            // 构建订单：根据商品所在仓库决定是否报关
            Order order;
            if (shopOrder.getWarehouseType().equals(WarehouseTypeEnum.BONDED.getCode())) {
                order = orderBuilder.buildApplyCustoms(shopOrder);
            } else {
                order = orderBuilder.buildNotApplyCustoms(shopOrder);
            }
//        BigDecimal amount = new BigDecimal("0.00");
//        for (SubOrder subOrder : order.getSubOrders()) {
//            List<Item> items = subOrder.getItems();
//            BigDecimal subAmount = new BigDecimal("0.00");
//            for (Item item : items) {
//                item.getAmount().setTotal(DecimalFormatUtils.format(new BigDecimal("0.01").multiply(new BigDecimal(item.getItemQuantity()))));
//                subAmount = subAmount.add(new BigDecimal(item.getAmount().getTotal()));
//            }
//            amount = amount.add(subAmount);
//            subOrder.getAmount().setTotal(com.shopping.core.tools.DecimalFormatUtils.format(subAmount));
//        }
//        order.getAmount().setTotal(com.shopping.core.tools.DecimalFormatUtils.format(amount));
            // 构建 payment
            RiskInfo riskInfo = new RiskInfo();
            riskInfo.setB0002("02");
            riskInfo.setD0008("1");
            riskInfo.setD0009("0");
            riskInfo.setD0010("Y");
            UmfToken umfToken = umfTokenTools.getUmfToken();
            placeOrder.setUmfToken(umfTokenTools.getUmfToken());
            logger.info("umfToken::::"+umfToken.getToken());
            Payment payment = PaymentBuilder.ofWxWeb(shopOrder.getUserName(), shopMember.getPhone(), shopOrder.getIdCardNo(), openId, order,
                    umfConfig.getFrontendUrl(), riskInfo).build();
            PlaceOrderResponse placeOrderResponse = placeOrder.placeOrderByWeChatWeb(payment);
            if (!placeOrderResponse.isSuccess()) {
                String code = placeOrderResponse.getMeta().getRetCode();
                map.put("message",placeOrderResponse.getMeta().getRetMsg());
                map.put("code",code);
                systemCacheManager.setCacheObject(CacheKeyConstant.ORDER_WX + shopMember.getId().toString(),map);
                response.setContentType("text/html;charset=utf-8");
                response.sendRedirect(CommonUtils.ipAdressUrl(request) + "/#/umfWechatPay");
                return;
//                UmfRetCodeEnum umfRetCodeEnum = UmfRetCodeEnum.convert(placeOrderResponse.getRetCode());
//                if (UmfRetCodeEnum.CODE_00060761.equals(umfRetCodeEnum)) {
//                    // 发送查询请求
//                    QueryOrderResponse queryOrderResponse = umfApi.getQueries().queryOrder(shopOrder.getOutOrderId());
//                    if (queryOrderResponse.isSuccess()) {
//                        // 由定时任务处理支付成功后的操作
//                        logger.info("该订单已支付成功, 请等待1~2分钟~");
//                        return;
//                    }
//                    logger.info("该订单正在支付中...请稍后");
//                    return;
//                }
//                logger.info(umfRetCodeEnum.getTips());
            }
            // 订单状态修改为支付中
//		orderForm.setOrder_status(OrderStatusEnum.PAYMENT_IN_PROGRESS.getCode());
            // 报关状态修改为未报关
            if (shopOrder.getWarehouseType().equals(WarehouseTypeEnum.BONDED.getCode())) {
                shopOrder.setApplyToCustomsState(ApplyToCustomsEnum.NOT_APPLY_TO_CUSTOMS.getCode());
            }
            shopOrder.setPayType(PayTypeEnum.UMF_WX_PUBLIC.getCode());
            shopOrder.setInitalRequest(placeOrderResponse.getOriginRequest());
            shopOrder.setInitalResponse(placeOrderResponse.getOriginResponse());
            shopOrder.setOutOrderId(placeOrderResponse.getPayment().getId());
            shopOrder.setSubOrderId(order.getSubOrders().get(0).getMerSubReferenceId());
            shopOrder.setMerReferenceId(order.getMerReferenceId());
            this.shopOrderService.updateById(shopOrder);

            PayInfo info = placeOrderResponse.getPayment().getPayer().getPayerInfo().getWechatInAppWeb().getPayInfo();
            String url = CommonUtils.getWebPath(request) + "/wechatNotifyUrl";
            String signStr = wxTools.sign("https://mp.weixin.qq.com/chooseWXPay?nonceStr=" + info.getNonceStr() + "&timestamp=" + info.getTimeStamp() + "&url=" + url);
            // 使用联动的密钥对该签名进行签名, 支付成功后页面传递该签名至后端验签
            String umfSign = SignUtils.sign(umfApi.getPrivateKey(), signStr);
            logger.info("signStr::::" + signStr);
            logger.info("umfSign::::" + umfSign);
            map.put("code", "0000");
            map.put("info", info);
            map.put("signStr", signStr);
            map.put("umfSign", umfSign);
            map.put("orderId", shopOrder.getId());
            systemCacheManager.setCacheObject(CacheKeyConstant.ORDER_WX + shopMember.getId().toString(),map);
            logger.info("======================UmfController wechatNotifyUrl End======================");
            response.setContentType("text/html;charset=utf-8");
            response.sendRedirect(CommonUtils.ipAdressUrl(request) + "/#/umfWechatPay");
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
        }
    }

    /**
     * 联动微信公众号支付获取参数
     *
     * @param apiRequest
     * @param request
     * @return
     */
    @ResponseBody
    @ApiOperation(value = "联动微信公众号支付获取参数", notes = "联动微信公众号支付获取参数", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/wechatNotifyDetail", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<WechatNotifyDetailResponseBody> wechatNotifyDetail(@RequestBody ApiRequest<WechatNotifyDetailRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<WechatNotifyDetailResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------UmfController wechatNotifyDetail Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            WechatNotifyDetailResponseBody responseBody = new WechatNotifyDetailResponseBody();
            // 1. 检查参数合法性
//            this.checkParams(apiRequest);

            // 2. 根據 type language 獲取內容
            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser == null|| loginUser.getShopMemberModel() == null) {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            ShopMemberModel memberModel = loginUser.getShopMemberModel();
            Map<String,Object> map = systemCacheManager.getCacheObject(CacheKeyConstant.ORDER_WX + memberModel.getId().toString());
            String code =  (String) map.get("code");
            if(!"0000".equals(code)){
                apiResponse.setHead(Head.buildVerifyFailResponseHead(apiRequest.getHead().getRequestId(),(String) map.get("message")));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            PayInfo info = (PayInfo) map.get("info");
            String signStr = (String) map.get("signStr");
            String umfSign = (String) map.get("umfSign");
            Long orderId = (Long) map.get("orderId");
            responseBody.setPayInfo(info);
            responseBody.setSignStr(signStr);
            responseBody.setUmfSign(umfSign);
            responseBody.setOrderId(orderId);
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new WechatNotifyDetailResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new WechatNotifyDetailResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------UmfController wechatNotifyDetail End---------------");
        }
        return apiResponse;
    }

    /**
     * 微信支付成功
     * 向渠道发送请求查询订单是否已支付成功
     *
     * @return payment_result
     */
    @ResponseBody
    @ApiOperation(value = "微信支付成功", notes = "微信支付成功", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/weChatPaySuccess", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<WeChatPaySuccessResponseBody> weChatPaySuccess(@RequestBody ApiRequest<WeChatPaySuccessRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<WeChatPaySuccessResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------UmfController weChatPaySuccess Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            WeChatPaySuccessResponseBody responseBody = new WeChatPaySuccessResponseBody();
            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            // 2. 根據 type language 獲取內容
            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser == null|| loginUser.getShopMemberModel() == null) {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            ShopOrder shopOrder = shopOrderService.getById(apiRequest.getBody().getId());
            if (shopOrder == null) {
                apiResponse.setHead(Head.buildVerifyFailResponseHead(apiRequest.getHead().getRequestId(),"该订单不存在"));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            if (!shopOrder.getStatus().equals(OrderStatusEnum.PAYMENTED.getCode())) {
                apiResponse.setHead(Head.buildVerifyFailResponseHead(apiRequest.getHead().getRequestId(),"该订单已支付成功"));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            umfApi.getQueries().setUmfToken(umfTokenTools.getUmfToken());
            QueryOrderResponse response = umfApi.getQueries().queryOrder(shopOrder.getOutOrderId());
            if (!response.isSuccess()) {
                if (UmfRetCodeEnum.CODE_00060761.getCode().equals(response.getRetCode())) {
                    apiResponse.setHead(Head.buildVerifyFailResponseHead(apiRequest.getHead().getRequestId(),"该订单正在支付中...请稍后"));
                    apiResponse.setBody(responseBody);
                    return apiResponse;
                }
            }
            try {
                CacheUtil.getLock(CacheKeyConstant.ALTER_ORDER_FORM + shopOrder.getId());
                // 处理该订单
                shopOrder.setChannelOrderNo(shopOrder.getOutOrderId());
                shopOrder.setChannelTransAmount(new BigDecimal(response.getPayment().getOrder().getAmount().getTotal()));
                this.payBackendHandler.handle(shopOrder);
            } catch (Exception e) {
                logger.error(ExceptionUtils.getStackTrace(e));
            } finally {
                CacheUtil.unlock(CacheKeyConstant.ALTER_ORDER_FORM + shopOrder.getId());
            }
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new WeChatPaySuccessResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new WeChatPaySuccessResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------UmfController wechatNotifyDetail End---------------");
        }
        return apiResponse;
    }

    /**
     * 退费通知
     */
    @RequestMapping(value = "/refund", method = RequestMethod.POST)
    public void refund(@RequestHeader String signature, @RequestBody String json) {
        logger.info("======================CustomsController notify Begin======================");
        logger.info("======================CustomsController notify End========================");
    }

    /**
     * 接收报关结果通知
     *
     * @param signature 签名
     * @param response  数据
     */
    @RequestMapping("/customs")
    public void notify(@RequestHeader String signature, @RequestBody CustomsDeclarationResponse response) {
        logger.info("======================CustomsController notify Begin======================");
        logger.info("signature:" + signature);
        logger.info(GsonUtils.objectToJson(response));
        // 验证签名
        SignUtils.verify(umfX509Certificate, signature, GsonUtils.objectToJson(response));
        if (response.isSuccess()) {
            CustomsDeclaration customsDeclaration = response.getCustomsDeclarations()[0];
            SubOrder subOrder = customsDeclaration.getSubOrder();
            ShopOrder shopOrder = shopOrderService.getByOrderSn(subOrder.getMerSubReferenceId());
            CacheUtil.getLock(CacheKeyConstant.ALTER_ORDER_FORM + shopOrder.getId());
            try {
                switch (customsDeclaration.getState()) {
                    case ACCEPTED:
                    case SUBMITED:
                        shopOrder.setApplyToCustomsState(ApplyToCustomsEnum.IN_APPLY_TO_CUSTOMS.getCode());
                        break;
                    case SUCCESS:
                        shopOrder.setApplyToCustomsState(ApplyToCustomsEnum.APPLY_TO_CUSTOMS_SUCCESS.getCode());
                        break;
                    // 默认为失败
                    default:
                        shopOrder.setApplyToCustomsState(ApplyToCustomsEnum.APPLY_TO_CUSTOMS_FAILED.getCode());
                }
                this.shopOrderService.updateById(shopOrder);
            }  finally {
                CacheUtil.unlock(CacheKeyConstant.ALTER_ORDER_FORM + shopOrder.getId());
            }
        }
        logger.info("======================CustomsController notify End========================");
    }


}
