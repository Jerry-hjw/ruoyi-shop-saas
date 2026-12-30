package com.ruoyi.shop.tools;

import cn.hutool.core.date.DateUtil;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.pay.sdk.umfDomestic.config.UmfDomesticConfig;
import com.ruoyi.pay.sdk.umfDomestic.core.GeneralRefund;
import com.ruoyi.pay.sdk.umfDomestic.core.PublicPayment;
import com.ruoyi.pay.sdk.umfDomestic.core.UmfDomesticApi;
import com.ruoyi.pay.sdk.umfDomestic.core.UmfDomesticComponent;
import com.ruoyi.pay.sdk.umfDomestic.model.UmfDomesticToken;
import com.ruoyi.pay.sdk.umfDomestic.model.request.UmfDomesticCancelTradeRequest;
import com.ruoyi.pay.sdk.umfDomestic.model.request.UmfDomesticPublicPaymentRequest;
import com.ruoyi.pay.sdk.umfDomestic.model.request.UmfDomesticRefundRequest;
import com.ruoyi.pay.sdk.umfDomestic.model.response.UmfDomesticCancelTradeResponse;
import com.ruoyi.pay.sdk.umfDomestic.model.response.UmfDomesticRefundResponse;
import com.ruoyi.shop.common.enums.OrderStatusEnum;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.shop.domain.ShopOrderItem;
import com.ruoyi.shop.domain.ShopOrderReturnApply;
import com.ruoyi.shop.service.IShopOrderItemService;
import com.ruoyi.shop.service.IShopOrderReturnApplyService;
import com.ruoyi.shop.service.IShopOrderService;
import com.ruoyi.system.service.ISysConfigService;
import com.umf.api.service.UmfService;
import com.umf.api.service.UmfServiceImpl;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 联动优势 国内 微信(公众号)支付接口工具类
 * @author ruoyi
 */
@Component
public class UmfDomesticTools {

    public static final Logger logger = LoggerFactory.getLogger(UmfDomesticTools.class);

    @Autowired
    private UmfDomesticApi umfDomesticApi;
    @Autowired
    private UmfDomesticToken umfDomesticToken;
    @Autowired
    private UmfDomesticConfig umfDomesticConfig;
    @Autowired
    private PublicPayment publicPayment;
    @Autowired
    private GeneralRefund generalRefund;
    @Autowired
    private IShopOrderService shopOrderService;
    @Autowired
    private IShopOrderItemService shopOrderItemService;
    @Autowired
    private ISysConfigService sysConfigService;
    @Autowired
    @Qualifier("shopOrderRefundApplyService")
    private IShopOrderReturnApplyService shopOrderRefundApplyService;


    //获取联动收银台返回路径
    public AjaxResult umfUrl(ShopOrder shopOrder){
        String merId = sysConfigService.getConfigValueByConfigKey("umf.domestic.mer.id");
        String keyPath = sysConfigService.getConfigValueByConfigKey("umf.domestic.p8.path");
        this.setToken(umfDomesticApi.getPublicPayment(),merId,keyPath);
        UmfDomesticPublicPaymentRequest publicPaymentRequest = new UmfDomesticPublicPaymentRequest();
        String outOrderId = shopOrder.getOrderSn() + "-" + RandomStringUtils.randomNumeric(3);

        publicPaymentRequest.setMerId(merId);
        publicPaymentRequest.setMerDate(DateUtils.parseDateToStr("yyyyMMdd",new Date()));
        publicPaymentRequest.setNotifyUrl(sysConfigService.getConfigValueByConfigKey("umf.domestic.public.notify.url"));
        publicPaymentRequest.setRetUrl(sysConfigService.getConfigValueByConfigKey("umf.domestic.public.ret.url"));
        publicPaymentRequest.setOrderId(outOrderId);
        publicPaymentRequest.setGoodsInf(buildGoodsInf(shopOrder));
        publicPaymentRequest.setAmount(String.valueOf(shopOrder.getPayAmount().multiply(new BigDecimal(100)).intValue()));
        logger.info("to pay umfDomesticApi  " + publicPaymentRequest);
        String url = umfDomesticApi.getPublicPayment().placeOrder(publicPaymentRequest);
        logger.info("to pay umfDomesticApi  return url " + url);
        shopOrder.setOutOrderId(outOrderId);
        return AjaxResult.success(url);
    }

    /**
     * 交易查询
     * 1	WAIT_BUYER_PAY	交易创建，等待买家付款
     * 2	TRADE_SUCCESS	交易成功，不能再次进行交易
     * 3	TRADE_CLOSE	交易关闭， 在指定时间段内未支付时关闭的交易	交易关闭，商户支付或者查询已经过期的订单后，订单状态才会改变为交易关闭
     * 4	TRADE_CANCEL	交易撤销
     * 5	TRADE_FAIL	交易失败
     * @param shopOrder
     * @return
     */
    public AjaxResult query(ShopOrder shopOrder){
        logger.info("query umf outOrderId " + shopOrder.getOutOrderId());
        String merId = sysConfigService.getConfigValueByConfigKey("umf.domestic.mer.id");
        String keyPath = sysConfigService.getConfigValueByConfigKey("umf.domestic.p8.path");
      //  keyPath = "E:/sys_doc/ruoyi/temp/__REDACTED_CERT_PATH__";
        Map reqMap = new HashMap();
        reqMap.put("mer_id", merId);
        reqMap.put("mer_date", shopOrder.getOutOrderId().substring(0,8));
        reqMap.put("order_id", shopOrder.getOutOrderId());

        UmfService instance = new UmfServiceImpl(merId,keyPath);
        Map respMap = instance.queryhistoryOrderMap(reqMap);

        logger.info("umfDomestic query pay  : " + (respMap == null ? "resp is null" : respMap.toString()));
        if (respMap != null && "TRADE_SUCCESS".equals(respMap.get("trade_state"))) {
            return AjaxResult.success();
        } else {
            String respMsg = null;
            if (respMap != null) {
                String tradeState = (String)respMap.get("trade_state");
                if ("WAIT_BUYER_PAY".equals(tradeState)) {
                    respMsg = "交易创建，等待买家付款";
                } else if ("TRADE_CLOSE".equals(tradeState)) {
                    respMsg = "交易关闭， 在指定时间段内未支付时关闭的交易。商户支付或者查询已经过期的订单后，订单状态才会改变为交易关闭";
                } else if ("TRADE_CANCEL".equals(tradeState)) {
                    respMsg = "交易撤销";
                } else if ("TRADE_FAIL".equals(tradeState)) {
                    respMsg = "交易失败";
                }
            }

           return AjaxResult.error(respMap == null ? "查询失败:response is null" : respMsg);
        }
    }

    /**
     * 退款查询
     * 1	REFUND_SUCCESS	退费成功
     * 2	REFUND_FAIL	退费失败
     * 3	REFUND_PROCESS	退费处理中	商户发起退费请求后，平台受理成功，则会返回此状态。
     * 4	REFUND_UNKNOWN	退费结果不明	当退费由于网络等诸多因素造成超时时，会返回此状态。
     * 5	REFUND_WAIT_AUDIT	企业版人工操作退款，等待人工审核	查询退款状态时会返回。
     * 6	MER_PROCESS	商户处理中	查询返回此字段需调用退款信息补录接口进行退款信息补录。
     * @param shopOrder
     * @return
     */
    public AjaxResult queryRefund(ShopOrder shopOrder){
        logger.info("query umf RefundMerReferenceId " + shopOrder.getRefundMerReferenceId());
        String merId = sysConfigService.getConfigValueByConfigKey("umf.domestic.mer.id");
        String keyPath = sysConfigService.getConfigValueByConfigKey("umf.domestic.p8.path");

        Map reqMap = new HashMap();
        reqMap.put("mer_id", merId);
        reqMap.put("refund_no", shopOrder.getRefundMerReferenceId());
        UmfService instance = new UmfServiceImpl(merId,keyPath);
        Map respMap = instance.queryRefundStateMap(reqMap);
        logger.info("umfDomestic query refund  : " + (respMap == null ? "resp is null" : respMap.toString()));
        if (respMap != null && "REFUND_SUCCESS".equals(respMap.get("refund_state"))) {
            return AjaxResult.success();
        } else {
            String respMsg = null;
            if (respMap != null) {
                String tradeState = (String)respMap.get("refund_state");
                if ("REFUND_FAIL".equals(tradeState)) {
                    respMsg = "退费失败";
                } else if ("REFUND_PROCESS".equals(tradeState)) {
                    respMsg = "退费处理中";
                } else if ("REFUND_UNKNOWN".equals(tradeState)) {
                    respMsg = "退费结果不明";
                } else if ("REFUND_WAIT_AUDIT".equals(tradeState)) {
                    respMsg = "企业版人工操作退款，等待人工审核";
                } else if ("MER_PROCESS".equals(tradeState)) {
                    respMsg = "商户处理中";
                }
            }

            return AjaxResult.error(respMap == null ? "查询失败:response is null" : respMsg);
        }
    }

    //撤销（当天）
    public AjaxResult cancel(ShopOrder shopOrder,boolean isRefundShippingAmount){
        String merId = sysConfigService.getConfigValueByConfigKey("umf.domestic.mer.id");
        String keyPath = sysConfigService.getConfigValueByConfigKey("umf.domestic.p8.path");
        this.setToken(umfDomesticApi.getCancel(),merId,keyPath);
        UmfDomesticCancelTradeRequest cancelTradeRequest = new UmfDomesticCancelTradeRequest();
        cancelTradeRequest.setMerId(merId);
        cancelTradeRequest.setMerDate(shopOrder.getOutOrderId().substring(0,8));

//        refundRequest.setNotifyUrl(sysConfigService.getConfigValueByConfigKey("umf.domestic.public.notify.url"));
        String refundNo = DateUtils.parseDateToStr("yyMMddHHmmss",new Date()) + RandomStringUtils.randomNumeric(4);
        cancelTradeRequest.setOrderId(shopOrder.getOutOrderId());
        ShopOrderReturnApply shopOrderReturnApply = shopOrderRefundApplyService.getByOrderId(shopOrder.getId());
        cancelTradeRequest.setAmount(String.valueOf(shopOrder.getPayAmount().multiply(new BigDecimal(100)).intValue()));
        try{
            UmfDomesticCancelTradeResponse cancelTradeResponse = umfDomesticApi.getCancel().cancel(cancelTradeRequest);
            if(cancelTradeResponse.isSuccess()){
                if("TRADE_CANCEL".equals(cancelTradeResponse.getTradeState())){
                    shopOrder.setStatus(OrderStatusEnum.REFUNDED_MONEY.getCode());
                }else{
                    return AjaxResult.error("渠道返回信息:" + cancelTradeResponse.getRetMsg());
                }
            }else{
                if(cancelTradeResponse != null){
                    return AjaxResult.error(cancelTradeResponse.getRetMsg());
                }
                return AjaxResult.error("渠道查询未成功，请稍后再试");
            }
        }catch (Exception e){
            logger.error(ExceptionUtils.getStackTrace(e));
            return AjaxResult.error("渠道查询未成功，请稍后再试");
        }
        shopOrder.setRefundMerReferenceId(refundNo);
        shopOrderService.updateById(shopOrder);
        return AjaxResult.success("退款成功");
    }

    //退款（当天交易不可退款）
    public AjaxResult generalRefund(ShopOrder shopOrder,boolean isRefundShippingAmount){
        String merId = sysConfigService.getConfigValueByConfigKey("umf.domestic.mer.id");
        String keyPath = sysConfigService.getConfigValueByConfigKey("umf.domestic.p8.path");
        this.setToken(umfDomesticApi.getGeneralRefund(),merId,keyPath);
        UmfDomesticRefundRequest refundRequest = new UmfDomesticRefundRequest();
        String outOrderId = shopOrder.getOrderSn() + "-" + RandomStringUtils.randomNumeric(3);
        refundRequest.setMerId(merId);
        refundRequest.setMerDate(shopOrder.getOutOrderId().substring(0,8));
//        refundRequest.setNotifyUrl(sysConfigService.getConfigValueByConfigKey("umf.domestic.public.notify.url"));
        String refundNo = DateUtils.parseDateToStr("yyMMddHHmmss",new Date()) + RandomStringUtils.randomNumeric(4);
        refundRequest.setOrderId(shopOrder.getOutOrderId());
        refundRequest.setRefundNo(refundNo);
        ShopOrderReturnApply shopOrderReturnApply = shopOrderRefundApplyService.getByOrderId(shopOrder.getId());
        BigDecimal refundAmount = shopOrderReturnApply.getReturnAmount();
        if(isRefundShippingAmount){
            refundAmount = refundAmount.add(shopOrder.getFreightAmount());
        }
        refundRequest.setRefundAmount(String.valueOf(refundAmount.multiply(new BigDecimal(100)).intValue()));
        refundRequest.setOrgAmount(String.valueOf(shopOrder.getPayAmount().multiply(new BigDecimal(100)).intValue()));
        try{
            UmfDomesticRefundResponse refundResponse = umfDomesticApi.getGeneralRefund().refund(refundRequest);
            if(refundResponse.isSuccess()){
                if("REFUND_SUCCESS".equals(refundResponse.getRefundState()) || "REFUND_PROCESS".equals(refundResponse.getRefundState())){
                    shopOrder.setStatus(OrderStatusEnum.REFUNDED_MONEY.getCode());
                }else{
                    return AjaxResult.error("渠道返回信息:" + refundResponse.getRetMsg());
                }
            }else{
                if(refundResponse != null){
                    return AjaxResult.error(refundResponse.getRetMsg());
                }
                return AjaxResult.error("渠道查询未成功，请稍后再试");
            }
        }catch (Exception e){
            logger.error(ExceptionUtils.getStackTrace(e));
            return AjaxResult.error("渠道查询未成功，请稍后再试");
        }
        shopOrder.setRefundMerReferenceId(refundNo);
        shopOrderService.updateById(shopOrder);
        return AjaxResult.success("退款成功");
    }



    //构建支付完成通知响应返回字符串
    public String buildNotifyDataParserMap(String requestParam) throws Exception{
        String merId = sysConfigService.getConfigValueByConfigKey("umf.domestic.mer.id");
        String keyPath = sysConfigService.getConfigValueByConfigKey("umf.domestic.p8.path");
        UmfService service = new UmfServiceImpl(merId,keyPath);
        Map resp = service.notifyDataParserMap(requestParam);
        String resmetaString = service.responseUMFMap(resp);
        return resmetaString;
    }

    public String buildGoodsInf(ShopOrder shopOrder){
        int count = 0;
        StringBuilder stringBuilder = new StringBuilder();
        List<ShopOrderItem> shopOrderItemList = shopOrderItemService.getOrderItemListByOrderId(shopOrder.getId());
        // 统计商品总数
        for (ShopOrderItem shopOrderItem : shopOrderItemList) {
            count += shopOrderItem.getProductQuantity();
            stringBuilder.append(shopOrderItem.getProductName());
            stringBuilder.append("  ");
        }
        if(stringBuilder.length() > 48){
            return stringBuilder.substring(0,8) + "....";
        }else{
            return stringBuilder.toString();
        }
    }

    public void setToken(UmfDomesticComponent umfDomesticComponent,String merId,String keyPath){
        umfDomesticComponent.getUmfDomesticToken().setUmfService(new UmfServiceImpl(merId,keyPath));
    }

    //检查支付时间
    public boolean checkTime(Date paymentTime) {
        //当前时间
        Date now = new Date();
        long nowNum = now.getTime();
        //支付时间
        long payTimeNum = paymentTime.getTime();
        //UMF结算时间
        long umfTime = DateUtil.parseDateTime(DateUtil.format(paymentTime, "yyyy-MM-dd") + " 07:00:00").getTime();
        if (DateUtil.isSameDay(now, paymentTime)) {
            //当当前时间与支付时间为同一天时，如果支付时间大于UMF结算时间则返回TRUE
            if (payTimeNum > umfTime) {
                return true;
            } else {
                //当支付时间小于UMF结算时间时，判断当前时间是否小于UMF结算时间，如果是则返回true，反之则false
                if (nowNum < umfTime) {
                    return true;
                } else {
                    return false;
                }
            }
        } else {
            //当支付时间与当前时间不为同一天时，判断支付时间时候小于UMF结算时间，若果是则返回false
            if (payTimeNum > umfTime) {
                //当支付时间大于UMF时，取得UMF的下一天为结算时间
                umfTime = umfTime + 1000 * 60 * 60 * 24;
                //如果当前时间小于UMF结算时间，则返回true，反之则false
                if (nowNum < umfTime) {
                    return true;
                } else {
                    return false;
                }
            } else {
                return false;
            }
        }
    }

    public static void main(String[] args){
        //20220421140338014-908  20220420192456048-937  20220421141646403-154
//        testQuery("20220425162036974-521");
//        testRefund("20220425152731206-491");
        //20220428154423917，20220428144358535，20220428143022778，20220428111608271，__REDACTED_EMAIL__

//        2204281503595568
//        2204281503548958
//        2204281504471145
//        2204281504349756
//        2204281550313069
//        testQueryRefund("2204281503595568");
//        testQueryRefund("2204290904597453");

//        testQueryRefund("2204281504349756");
      //  testQueryRefund("2207051142106601");


//        20220428103523451-779
//        20220428111608271-599
//        20220428143022778-312
//        20220428144358535-275
//        20220428154423917-870

//        testRefund("20220428111608271-599", "2204281503548958", "200");
//        testRefund("20220428143022778-312", "2204281504471145", "200");
//        testRefund("20220428144358535-275", "2204281504349756", "200");
//        testRefund("20220428154423917-870", "2204281550313069", "200");

//        testRefund("20220704221646205-052", "220705   11 42  10 6601", "1854000");

        testRefund("20220717204726429-787", "2207181426106601", "116000");

    }

    /**
     *
     * @param orderId 20220428103523451-779
     * @param refundNo 2204281503548958
     * @param amount  单位为分
     */
    public static void testRefund (String orderId, String refundNo, String amount) {

        //模拟退款请求
        Map reqMap = new HashMap();
        reqMap.put("mer_id","53654");
        reqMap.put("mer_date", orderId.substring(0, 8));
        reqMap.put("order_id",orderId);
        reqMap.put("refund_no", refundNo);
        reqMap.put("refund_amount", amount);
        reqMap.put("org_amount", amount);
        UmfService instance = new UmfServiceImpl("53654","E:/sys_doc/ruoyi/temp/__REDACTED_CERT_PATH__");
        Map respMap = instance.generalRefundMap(reqMap);
        System.out.println(orderId + " refund " +respMap.toString());
    }

    public static void testQueryRefund (String refundNo) {

        //模拟退款请求
        Map reqMap = new HashMap();
        reqMap.put("mer_id","53654");
        reqMap.put("refund_no",refundNo);
        UmfService instance = new UmfServiceImpl("53654","E:/sys_doc/ruoyi/temp/__REDACTED_CERT_PATH__");
        Map respMap = instance.queryRefundStateMap(reqMap);
        System.out.println(refundNo + " query refund " +respMap.toString());
    }

    public static void testQuery (String orderId) {

        Map reqMap = new HashMap();
        reqMap.put("mer_id", "53654");
        reqMap.put("mer_date", "20220420");
        reqMap.put("order_id","20220420192456048-937");

        //模拟查询订单信息

        UmfService instance = new UmfServiceImpl("53654","E:/sys_doc/ruoyi/temp/__REDACTED_CERT_PATH__");
        Map respMap = instance.queryhistoryOrderMap(reqMap);
        System.out.println(respMap.toString());
    }
    //准备查询订单信息
    public static Map prepareQueryhistoryOrder(){
        Map reqMap = new HashMap();
        reqMap.put("mer_id", "53654");
        reqMap.put("mer_date", "20220420");
        reqMap.put("order_id","20220420192456048-937");
        return reqMap;
    }

}
