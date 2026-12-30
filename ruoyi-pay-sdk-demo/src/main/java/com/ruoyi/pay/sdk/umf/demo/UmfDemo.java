package com.ruoyi.pay.sdk.umf.demo;


import com.ruoyi.pay.sdk.umf.config.UmfConfig;
import com.ruoyi.pay.sdk.umf.constant.DateFormatConstant;
import com.ruoyi.pay.sdk.umf.core.PlaceOrder;
import com.ruoyi.pay.sdk.umf.core.UmfApi;
import com.ruoyi.pay.sdk.umf.core.build.AmountBuilder;
import com.ruoyi.pay.sdk.umf.enums.UmfLinkNameEnums;
import com.ruoyi.pay.sdk.umf.model.UmfToken;
import com.ruoyi.pay.sdk.umf.model.response.AccessToken;
import com.ruoyi.pay.sdk.umf.model.response.OauthRequest;
import com.ruoyi.pay.sdk.umf.model.response.PlaceOrderResponse;
import com.ruoyi.pay.sdk.umf.model.response.Response;
import com.ruoyi.pay.sdk.umf.util.GsonUtils;
import com.ruoyi.pay.sdk.umf.util.HttpUtils;
import com.ruoyi.pay.sdk.umf.util.UmfUrlUtils;
import com.umf.api.payments.Link;
import com.umf.api.payments.Order;
import com.umf.api.payments.RiskInfo;
import com.umf.api.payments.SubOrder;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.util.ArrayList;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Controller
@RequestMapping("/umfdemo")
public class UmfDemo {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final UmfConfig umfConfig;

    private final PlaceOrder umfPlaceOrder;

    private final OauthRequest oauthRequest;

    private final UmfApi umfApi;

    @RequestMapping(value = "/h5pay")
    public void h5pay(HttpServletRequest request, HttpServletResponse response) {
        AccessToken accessToken = GsonUtils.jsonToObject(HttpUtils.doPost(UmfUrlUtils.getOauthAuthorize(), GsonUtils.objectToJson(oauthRequest)), AccessToken.class);
        logger.info("umf access token: " + accessToken.getAccessToken());
        UmfToken umfToken = new UmfToken();
        umfToken.setToken(accessToken.getAccessToken());
        umfToken.setExpiresIn(accessToken.getExpiresIn());
        umfPlaceOrder.setUmfToken(umfToken);
        // 获取微信openId
        String url = UmfUrlUtils.getWeChatOpenId(umfConfig.getNotifyWxUrl() + "?order_id=" + System.currentTimeMillis());
        String result = HttpUtils.doGet(url, umfPlaceOrder.getUmfToken().getToken());

        Response resultResponse = GsonUtils.jsonToObject(result, Response.class);
        String link = resultResponse.getLinkHref(UmfLinkNameEnums.WE_CHAT);
        com.ruoyi.pay.sdk.util.HttpUtils.sendRedirect(response, link);
    }

    @RequestMapping(value = "/cashDesk")
    public void cashDesk(HttpServletRequest request, HttpServletResponse response) {
        AccessToken accessToken = GsonUtils.jsonToObject(HttpUtils.doPost(UmfUrlUtils.getOauthAuthorize(), GsonUtils.objectToJson(oauthRequest)), AccessToken.class);
        logger.info("umf access token: " + accessToken.getAccessToken());
        // 风险信息
        RiskInfo riskInfo = new RiskInfo();
        // trans_type, 01 : 充值, 02 : 消费
        riskInfo.setB0002("02");

        UmfToken umfToken = new UmfToken();
        umfToken.setToken(accessToken.getAccessToken());
        umfToken.setExpiresIn(accessToken.getExpiresIn());
        umfPlaceOrder.setUmfToken(umfToken);

        // Order 对象
        Order order = new Order();
        // 今天 yyyyMMdd
        String today = DateFormatUtils.format(System.currentTimeMillis(), DateFormatConstant.SHORT_DATE);
        order.setMerDate(today);
        order.setMerReferenceId(String.valueOf(System.currentTimeMillis()));
        order.setSubOrders(new ArrayList<SubOrder>());
        order.setOrderSummary("请支付您在酒微仓的订单");
        order.setAmount(AmountBuilder.buildCny(new BigDecimal(100)));
        // 收银台下单
        PlaceOrderResponse placeOrderResponse = this.umfApi.getPlaceOrder().placeOrderByCashierDesk(order, umfConfig.getBackendUrl(), umfConfig.getFrontendUrl(), riskInfo);
        // 从 orderResponse 获取收银台地址
        Link link = placeOrderResponse.getLink(UmfLinkNameEnums.UPAY);
        com.ruoyi.pay.sdk.util.HttpUtils.sendRedirect(response, link.getHref());
    }
}
