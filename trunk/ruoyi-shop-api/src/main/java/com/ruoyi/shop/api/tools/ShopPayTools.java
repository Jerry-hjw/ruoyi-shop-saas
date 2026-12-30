package com.ruoyi.shop.api.tools;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.github.kevinsawicki.http.HttpRequest;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.model.exception.ApiErrorCode;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.shop.common.enums.*;
import com.ruoyi.shop.domain.*;
import com.ruoyi.shop.model.api.request.body.order.*;
import com.ruoyi.shop.model.api.request.body.uepay.GetOpenIdRequestBody;
import com.ruoyi.shop.model.api.response.body.order.*;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import javax.servlet.http.HttpServletRequest;
import com.ruoyi.shop.model.api.response.body.uepay.GetOpenIdResponseBody;

@Component
public class ShopPayTools extends ShopBaseTools {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    /**
     * 获取支付方式
     */
    public void handleGetPayType(GetPayTypeResponseBody responseBody, GetPayTypeRequestBody requestBody, HttpServletRequest request) throws Exception {
        // 1. 检查用户是否登录
        super.getLoginUser(request);
        //2. 校验数据是否正确
        this.checkGetPayType(requestBody);
        //3. 处理返回数据
        this.setGetPayTypeResponseBody(responseBody,requestBody);
    }

    public void checkGetPayType(GetPayTypeRequestBody requestBody) {

    }

    public void setGetPayTypeResponseBody(GetPayTypeResponseBody responseBody, GetPayTypeRequestBody requestBody) {
        responseBody.setPayType(shopPayTypeStatusService.getByWarehouse(requestBody.getWarehouseType()));
        if(requestBody.getId() != null){
            ShopOrder shopOrder = shopOrderService.getById(requestBody.getId());
            responseBody.setOutOrderId(shopOrder.getOutOrderId());
            responseBody.setTime(this.getCancelTimeOut(shopOrder));
        }
    }

    /**
     * 支付
     */
    public void handlePayOrder(PayOrderResponseBody responseBody, PayOrderRequestBody requestBody, HttpServletRequest request) throws Exception {
        // 1. 检查用户是否登录
        super.getLoginUser(request);
        //2. 校验数据是否正确
        this.checkPayOrder(requestBody);
        //3. 处理返回数据
        this.setPayOrderResponseBody(responseBody,requestBody,request);
    }

    public void checkPayOrder(PayOrderRequestBody requestBody) {

    }

    public void setPayOrderResponseBody(PayOrderResponseBody responseBody, PayOrderRequestBody requestBody, HttpServletRequest request) {
        //3.通过ID获取订单表信息
        ShopOrder shopOrder = shopOrderService.getById(requestBody.getOrderId());
        if (!OrderStatusEnum.PENDING_PAYMENT.getCode().equals(shopOrder.getStatus())) {
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"该订单状态不是待付款");
        }
        //4.调用支付接口，返回自动提交表单
        AjaxResult ajaxResult = payHandle.handle(shopOrder, requestBody.getPayType(), requestBody.getOpenId(), request);
        String html = String.valueOf(ajaxResult.get("msg"));
        if(!ajaxResult.isSuccess() || StringUtils.isEmpty(html)){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),html);
        }
        responseBody.setHtml(html);

    }

    /**
     * 支付状态查询
     */
    public void handleQueryOrder(QueryOrderResponseBody responseBody, QueryOrderRequestBody requestBody, HttpServletRequest request) throws Exception {
        // 1. 检查用户是否登录
        super.getLoginUser(request);
        //2. 校验数据是否正确
        this.checkQueryOrder(requestBody);
        //3. 处理返回数据
        this.setQueryOrderResponseBody(responseBody,requestBody);
    }

    public void checkQueryOrder(QueryOrderRequestBody requestBody) {

    }

    public void setQueryOrderResponseBody(QueryOrderResponseBody responseBody, QueryOrderRequestBody requestBody) {
        //3.通过ID获取订单表信息
        ShopOrder shopOrder = shopOrderService.getById(requestBody.getOrderId());
        if (!OrderStatusEnum.PENDING_PAYMENT.getCode().equals(shopOrder.getStatus())) {
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"该订单不是待付款状态");
        }
        //4.调用支付查询接口，返回自动提交表单
        AjaxResult ajaxResult = queryOrderHandle.handle(shopOrder);
        if(ajaxResult.isSuccess()){
            throw new ApiException(ApiErrorCode.CODE_500.getCode(),ApiErrorCode.CODE_500.getMessage());
        }
    }

    public GetOpenIdResponseBody getOpenId(GetOpenIdRequestBody requestBody, HttpServletRequest request){
        super.getLoginUser(request);
        if(requestBody.getCode().isEmpty()){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"Code不能为空");
        }
        String appId = sysConfigService.getConfigValueByConfigKey("uepay.wx.appid");
        String appSecret = sysConfigService.getConfigValueByConfigKey("uepay.wx.appsecret");
        logger.info("appId = "+appId+" appSecret = "+appSecret);
        String resp = HttpRequest.get("https://api.weixin.qq.com/sns/oauth2/access_token?appid="+appId+"&secret = "__REDACTED_SECRET__"&code="+requestBody.getCode()+"&grant_type=authorization_code")
                .contentType(HttpRequest.CONTENT_TYPE_JSON, HttpRequest.CHARSET_UTF8)
                .trustAllCerts().trustAllHosts()
                .connectTimeout(60 * 1000)
                .readTimeout(60 * 1000).body();
        logger.info("resp = "+resp);
        GetOpenIdResponseBody responseBody;
        if(!resp.isEmpty()){
            JSONObject obj = JSON.parseObject(resp);
            if(obj.get("errcode") != null){
                throw new ApiException(ApiErrorCode.CODE_02.getCode(),obj.get("errmsg").toString());
            }else {
                responseBody = JSON.parseObject(resp, GetOpenIdResponseBody.class);
            }
        }else {
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"系统错误");
        }
        return responseBody;
    }

}
