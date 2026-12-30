package com.ruoyi.shop.tools;

import com.alibaba.fastjson.JSON;
import com.google.gson.reflect.TypeToken;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.pay.sdk.umf.config.UmfConfig;
import com.ruoyi.pay.sdk.umf.constant.DecimalFormatConstant;
import com.ruoyi.pay.sdk.umf.core.PlaceOrder;
import com.ruoyi.pay.sdk.umf.core.RefundApi;
import com.ruoyi.pay.sdk.umf.core.UmfApi;
import com.ruoyi.pay.sdk.umf.core.build.CustomsDeclarationBuilder;
import com.ruoyi.pay.sdk.umf.enums.UmfCustomsEnum;
import com.ruoyi.pay.sdk.umf.enums.UmfCustomsErrorCodeEnum;
import com.ruoyi.pay.sdk.umf.enums.UmfLinkNameEnums;
import com.ruoyi.pay.sdk.umf.enums.UmfRetCodeEnum;
import com.ruoyi.pay.sdk.umf.model.RefundInfos;
import com.ruoyi.pay.sdk.umf.model.UmfToken;
import com.ruoyi.pay.sdk.umf.model.response.Response;
import com.ruoyi.pay.sdk.umf.model.response.*;
import com.ruoyi.pay.sdk.umf.util.DecimalFormatUtils;
import com.ruoyi.pay.sdk.umf.util.GsonUtils;
import com.ruoyi.pay.sdk.umf.util.HttpUtils;
import com.ruoyi.pay.sdk.umf.util.UmfUrlUtils;
import com.ruoyi.shop.builder.OrderBuilder;
import com.ruoyi.shop.builder.RefundBuilder;
import com.ruoyi.shop.common.enums.ApplyToCustomsEnum;
import com.ruoyi.shop.common.enums.OrderStatusEnum;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.shop.domain.ShopOrderItem;
import com.ruoyi.shop.service.IShopOrderItemService;
import com.ruoyi.shop.service.IShopOrderService;
import com.ruoyi.system.service.ISysConfigService;
import com.umf.api.payments.*;
import com.umf.api.payments.enums.RefundState;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * @author ruoyi
 */
@Component
public class UmfTools {

    public static final Logger logger = LoggerFactory.getLogger(UmfTools.class);

    @Autowired
    private UmfApi umfApi;
    @Autowired
    private UmfTokenTools umfTokenTools;
    @Autowired
    private UmfConfig umfConfig;
    @Autowired
    private PlaceOrder umfPlaceOrder;
    @Autowired
    private OrderBuilder orderBuilder;
    @Autowired
    private RefundBuilder refundBuilder;
    @Autowired
    private RefundApi refundApi;
    @Autowired
    private UmfTools umfTools;
    @Autowired
    private IShopOrderService shopOrderService;
    @Autowired
    private IShopOrderItemService shopOrderItemService;
    @Autowired
    private ISysConfigService sysConfigService;

    private List<Bank> bankList;

    private String bankListJson;

    /**
     * 获取银行卡列表
     *
     * @return bankList
     */
    public List<Bank> getBankList() {
        if (bankList != null) {
            return bankList;
        }
        checkAndUpdateToken();
        Map<String, Object> response = GsonUtils.jsonToObject(HttpUtils.doGet(UmfUrlUtils.getBankList(), umfApi.getUmfToken().getToken()), new TypeToken<Map<String, Object>>() {
        }.getType());
        if (response != null) {
            String bankListJson = GsonUtils.objectToJson(response.get("banks"));
            bankList = GsonUtils.jsonToObject(bankListJson, new TypeToken<List<Bank>>() {
            }.getType());
        }
        if (bankList == null) {
            throw new RuntimeException("获取银行卡列表失败");
        }
        return bankList;
    }

    public String getBankListJson() {
        if (bankListJson != null) {
            return bankListJson;
        }
        bankListJson = JSON.toJSONString(getBankList());
        return bankListJson;
    }

    public void checkAndUpdateToken() {
        // 检查 token
        UmfToken umfToken = umfTokenTools.getUmfToken();
        umfApi.setUmfToken(umfToken);
    }

    //获取联动收银台返回路径
    public AjaxResult umfUrl(ShopOrder shopOrder){
        umfPlaceOrder.setUmfToken(umfTokenTools.getUmfToken());
        // 风险信息
        RiskInfo riskInfo = new RiskInfo();
        // trans_type, 01 : 充值, 02 : 消费
        riskInfo.setB0002("02");
        // Order 对象
        Order order = orderBuilder.buildNotApplyCustoms(shopOrder);
        // 收银台下单
        PlaceOrderResponse placeOrderResponse = this.umfApi.getPlaceOrder().placeOrderByCashierDesk(order, umfConfig.getBackendUrl(), umfConfig.getFrontendUrl(), riskInfo);
        // 从 orderResponse 获取收银台地址
        if(!placeOrderResponse.isSuccess()){
            return AjaxResult.error(placeOrderResponse.getRetMsg());
        }
        Link link = placeOrderResponse.getLink(UmfLinkNameEnums.UPAY);
        shopOrder.setOutOrderId(placeOrderResponse.getPaymentId());
        shopOrder.setPayUrl(link.getHref());
        shopOrder.setApplyToCustomsState(ApplyToCustomsEnum.NOT_APPLY_TO_CUSTOMS.getCode());
        shopOrder.setInitalRequest(placeOrderResponse.getOriginRequest());
        shopOrder.setInitalResponse(placeOrderResponse.getOriginResponse());
        shopOrder.setSubOrderId(order.getSubOrders().get(0).getMerSubReferenceId());
        shopOrder.setMerReferenceId(order.getMerReferenceId());
        return AjaxResult.success(link.getHref());
    }

    /**
     * 通过联动拉起微信支付链接
     *
     * @param shopOrder shopOrder
     * @return link
     */
    public AjaxResult umfWxPublic(ShopOrder shopOrder) {
        umfPlaceOrder.setUmfToken(umfTokenTools.getUmfToken());
        String url = UmfUrlUtils.getWeChatOpenId(umfConfig.getNotifyWxUrl() + "?order_id=" + shopOrder.getOrderSn());
        String result =HttpUtils.doGet(url, umfPlaceOrder.getUmfToken().getToken());
        Response response = GsonUtils.jsonToObject(result, Response.class);
//        if (response == null) {
//            return null;
//        }
        if (!response.isSuccess()) {
            return AjaxResult.error(response.getRetMsg());
        }
        String link = response.getLinkHref(UmfLinkNameEnums.WE_CHAT);
        if (StringUtils.isEmpty(link)) {
            return null;
        }
        return AjaxResult.success(link);
    }

    //联动退款
    public AjaxResult umfPayRefund(ShopOrder shopOrder, boolean isRefundShippingAmount) {

        refundApi.setUmfToken(umfTokenTools.getUmfToken());

//        Queries queries = umfApi.getQueries();
        RefundApi refundApi = umfApi.getRefundApi();
        // 根据 orderForm 重新构建 order, 再进行退款
//        List<GoodsCartRefund> refundList = orderForm.getOrderFormRefund().getGoodsCartRefundList();
        Refund refundInfo = refundBuilder.build(shopOrder, umfConfig.getNotifyRefundUrl(), isRefundShippingAmount);
        // 记录退费流水号
        shopOrder.setRefundMerReferenceId(refundInfo.getOrder().getMerReferenceId());

        // 退款金额转成分
//        Order order = refundInfo.getOrder();
//        SubOrder subOrder = order.getSubOrders().get(0);
//        BigDecimal subOrderAmount = BigDecimal.ZERO;
//        for (Item item : subOrder.getItems()) {
//            item.setAmount(AmountBuilder.buildCny(DecimalUtils.ZERO_POINT_ZERO_ONE.multiply(new BigDecimal(item.getItemQuantity()))));
//            subOrderAmount = subOrderAmount.add(new BigDecimal(item.getAmount().getTotal()));
//        }
//        subOrder.setAmount(AmountBuilder.buildCny(subOrderAmount));
//        order.setAmount(subOrder.getAmount());

        RefundResponse refundResponse = refundApi.refund(shopOrder.getOutOrderId(), refundInfo);

        if (!refundResponse.isSuccess()) {
            UmfRetCodeEnum umfRetCodeEnum = UmfRetCodeEnum.convert(refundResponse.getRetCode());
            switch (umfRetCodeEnum) {
                // 00200096, 与 00060861 代表退款已经受理
                case CODE_00200096:
                case CODE_00060861:
                    RefundState state = refundResponse.getState();
                    if (state != null) {
                        switch (state) {
                            case REFUND_SUCCESS:
                                shopOrder.setStatus(OrderStatusEnum.REFUNDED_MONEY.getCode());
                                break;
                            case REFUND_PROCESS:
                                shopOrder.setStatus(OrderStatusEnum.REFUNDED_MONEY.getCode());
                                break;
                            default:
                                if (umfRetCodeEnum.equals(UmfRetCodeEnum.CODE_00200096) || umfRetCodeEnum.equals(UmfRetCodeEnum.CODE_00060861)) {
                                    shopOrder.setStatus(OrderStatusEnum.REFUNDED_MONEY.getCode());
                                } else {
                                    shopOrder.setStatus(OrderStatusEnum.REFUNDED_MONEY.getCode());
                                }
                        }
                    } else {
                        if (umfRetCodeEnum.equals(UmfRetCodeEnum.CODE_00200096) || umfRetCodeEnum.equals(UmfRetCodeEnum.CODE_00060861)) {
                            shopOrder.setStatus(OrderStatusEnum.REFUNDED_MONEY.getCode());
                        } else {
                            shopOrder.setStatus(OrderStatusEnum.REFUNDED_MONEY.getCode());
                        }
                    }
                    return AjaxResult.success("退款成功");
                case CODE_00060767:
                    return AjaxResult.error("渠道返回信息:" + umfRetCodeEnum.getTips());
                default:
                    return AjaxResult.error("渠道返回信息：" + umfRetCodeEnum.getTips());
            }
        }
        shopOrder.setStatus(OrderStatusEnum.REFUNDED_MONEY.getCode());
        shopOrderService.updateById(shopOrder);
        return AjaxResult.success("退款成功");
    }


    //联动退款查询

    public AjaxResult umfQueryRefund(ShopOrder shopOrder) {

        refundApi.setUmfToken(umfTokenTools.getUmfToken());

        umfApi.getQueries().setUmfToken(umfTokenTools.getUmfToken());
        // 查询 payment
        SelfPaymentRefundResponse selfPaymentRefundResponse = umfApi.getQueries().selfPaymentRefund(shopOrder.getOutOrderId());

        if (!selfPaymentRefundResponse.isSuccess()) {
            return AjaxResult.error("渠道退款查询失败: " + selfPaymentRefundResponse.getRetMsg());
        }
        if(selfPaymentRefundResponse.getRefund() != null && selfPaymentRefundResponse.getRefund().getRefundInfosList() != null && selfPaymentRefundResponse.getRefund().getRefundInfosList().size()>0){
            RefundInfos refundInfos = selfPaymentRefundResponse.getRefund().getRefundInfosList().get(0);
            if(RefundState.REFUND_SUCCESS.equals(refundInfos.getState())){
                // 记录退费流水号
                shopOrder.setRefundMerReferenceId(refundInfos.getMerReferenceId());
                shopOrder.setStatus(OrderStatusEnum.REFUNDED_MONEY.getCode());
                return AjaxResult.success("退款成功");
            }
        }else{
            return AjaxResult.error("渠道处理中");
        }
        UmfRetCodeEnum umfRetCodeEnum = UmfRetCodeEnum.convert(selfPaymentRefundResponse.getRetCode());
        return AjaxResult.success(umfRetCodeEnum.getMessage());

    }

    /**
     * 报关
     *
     * @param selfPaymentRefundResponse 查询返回报文
     * @param shopOrder 订单实体
     */
    public void applyToCustomsHandle(SelfPaymentRefundResponse selfPaymentRefundResponse, ShopOrder shopOrder) {
        CustomsDeclarationResponse customsDeclarationResponse = applyToCustoms(selfPaymentRefundResponse, shopOrder);
        logger.info(customsDeclarationResponse.getOriginResponse());
        // 如果正常返回数据, 根据返回的报关状态修改 orderForm 报关状态
        if (customsDeclarationResponse.isSuccess()) {
            CustomsDeclaration customsDeclaration = customsDeclarationResponse.getCustomsDeclarations()[0];
            if (StringUtils.isEmpty(shopOrder.getApplyToCustomsId())) {
                shopOrder.setApplyToCustomsId(customsDeclaration.getId());
            }
            shopOrder.setChannelOrderNo(customsDeclaration.getSubOrder().getSubCustomsTrace());
            // 根据报关 id 查询报关状态
            customsDeclarationResponse = umfApi.getApplyToCustoms().customsDeclarationQuery(customsDeclaration.getId());
            logger.info("apply to customs query:" + customsDeclarationResponse.getOriginResponse());
            if (customsDeclarationResponse.isSuccess()) {
                customsDeclaration = customsDeclarationResponse.getCustomsDeclarations()[0];
                switch (customsDeclaration.getState()) {
                    case SUCCESS:
                        // 报关成功
                        shopOrder.setApplyToCustomsState(ApplyToCustomsEnum.APPLY_TO_CUSTOMS_SUCCESS.getCode());
                        shopOrder.setApplyToCustomsId(customsDeclaration.getId());
                        break;
                    case FAIL:
                        // 报关失败
                        shopOrder.setApplyToCustomsState(ApplyToCustomsEnum.APPLY_TO_CUSTOMS_FAILED.getCode());
                        break;
                    default:
                        // 报关中
                        shopOrder.setApplyToCustomsState(ApplyToCustomsEnum.IN_APPLY_TO_CUSTOMS.getCode());
                }
            }
        } else if (UmfCustomsErrorCodeEnum.CODE_00280033.getCode().equals(customsDeclarationResponse.getRetCode())) {
            // 报关中
            shopOrder.setApplyToCustomsState(ApplyToCustomsEnum.IN_APPLY_TO_CUSTOMS.getCode());
        }
        shopOrder.setApplyToCustomsResponseMessage(customsDeclarationResponse.getRetMsg());
        this.shopOrderService.updateById(shopOrder);
    }

    public CustomsDeclarationResponse applyToCustoms(SelfPaymentRefundResponse response, ShopOrder shopOrder) {
        if (!response.isSuccess()) {
            return null;
        }
        String orderId = response.getPayment().getOrder().getMerReferenceId();
        if (StringUtils.isEmpty(orderId)) {
            return null;
        }
        Payment payment = response.getPayment();
        SubOrder subOrder;
        BigDecimal totalAmount = new BigDecimal(0);
        subOrder = response.getPayment().getOrder().getSubOrders().get(0);
        // 遍历 gcs 构建 SubOrder
        List<ShopOrderItem> shopOrderItemList = this.shopOrderItemService.getOrderItemListByOrderId(shopOrder.getId());
        SubOrder customsSubOrder = orderBuilder.buildOldSubOrder(shopOrder,shopOrderItemList);
        if (subOrder.getItems() != null) {
            for (Item item : subOrder.getItems()) {
                Item customsItem = new Item();
                customsItem.setMerItemId(item.getMerItemId());
                customsSubOrder.getItems().add(customsItem);
                totalAmount = totalAmount.add(new BigDecimal(item.getAmount().getTotal()));
            }
        } else {
            totalAmount = totalAmount.add(new BigDecimal(subOrder.getAmount().getTotal()));
        }
//        if (orderForm.getFreightDiscountAmount() != null) {
//        	// customsSubOrder.getItems().get(0).setAmount(AmountBuilder.buildTotalCny(new BigDecimal(customsSubOrder.getItems().get(0).getAmount().getTotal()).subtract(couponInfo.getCoupon().getCoupon_amount())));
//            // customsSubOrder.setAmount(AmountBuilder.buildTotalCny(new BigDecimal(customsSubOrder.getAmount().getTotal()).subtract(orderForm.getFreightDiscountAmount())));
//            totalAmount = totalAmount.subtract(orderForm.getFreightDiscountAmount());
//        }
        String merchantCustomsNumber = sysConfigService.getConfigValueByConfigKey("merchant.customs.number");
        String umfCustomsNotifyUrl = sysConfigService.getConfigValueByConfigKey("umf.customs.notify.url");
        // 构建报关对象
        CustomsDeclaration customsDeclaration = CustomsDeclarationBuilder.build(UmfCustomsEnum.GZHG,
                merchantCustomsNumber, umfCustomsNotifyUrl, customsSubOrder,
                DecimalFormatUtils.format(DecimalFormatConstant.TWO_DECIMALS,totalAmount));
        umfApi.getApplyToCustoms().setUmfToken(umfTokenTools.getUmfToken());
        return umfApi.getApplyToCustoms().customsDeclaration(payment.getId(), customsDeclaration);
    }

}
