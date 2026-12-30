package com.ruoyi.shop.handler;

import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.pay.sdk.easylink.enums.EasylinkMallPaymentStatus;
import com.ruoyi.pay.sdk.easylinkmall.model.response.ElmallQueryResponse;
import com.ruoyi.pay.sdk.umf.core.UmfApi;
import com.ruoyi.pay.sdk.umf.model.response.QueryOrderResponse;
import com.ruoyi.shop.common.enums.PayTypeEnum;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.shop.tools.*;
import com.umf.api.payments.enums.PaymentState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class QueryOrderHandle {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private PayBackendHandler payBackendHandler;
//    @Autowired
//    private IShopOrderService shopOrderService;
//    @Autowired
//    private ELPayTools elPayTools;
    @Autowired
    private ELmallPayTools elmallPayTools;
    @Autowired
    private UmfApi umfApi;
    @Autowired
    private UmfTokenTools umfTokenTools;
    @Autowired
    private UmfDomesticTools umfDomesticTools;
    @Autowired
    private UePayTools uePayTools;
    @Autowired
    private UmsTools umsTools;

    public synchronized AjaxResult handle(ShopOrder shopOrder){
        AjaxResult ajaxResult = AjaxResult.error();

        if(PayTypeEnum.EASYLINK.getCode().equals(shopOrder.getPayType())){
//            ajaxResult = this.easyLinkQuery(shopOrder);
            ajaxResult = this.easylinkMallQuery(shopOrder);

        }else if(PayTypeEnum.UMF_BANK_CARD.getCode().equals(shopOrder.getPayType())
                || PayTypeEnum.UMF_DESK.getCode().equals(shopOrder.getPayType())
                || PayTypeEnum.UMF_WX_PUBLIC.getCode().equals(shopOrder.getPayType())){
            ajaxResult = this.umfQuery(shopOrder);
        } else if (PayTypeEnum.UMF_DOMESTIC_WX_PUBLIC.getCode().equals(shopOrder.getPayType())) {
            ajaxResult = this.umDomesticQuery(shopOrder);
        }else if (PayTypeEnum.UEPAY.getCode().equals(shopOrder.getPayType())) {
            ajaxResult = this.uePayTools.query(shopOrder);
        }else if (PayTypeEnum.UMS_DH_WX_PAY.getCode().equals(shopOrder.getPayType()) || PayTypeEnum.UMS_DH_BANK_PAY.getCode().equals(shopOrder.getPayType())) {
            ajaxResult = this.umsTools.query(shopOrder);
        }
        if(ajaxResult.isSuccess()){
            payBackendHandler.handle(shopOrder);
        }
        return ajaxResult;
    }

//    public AjaxResult easyLinkQuery(ShopOrder shopOrder){
//        ElQueryResponse response = elPayTools.query(shopOrder);
//        if(response == null){
//            return AjaxResult.error("渠道通讯失败");
//        }
//        if(!"00".equals(response.getRespCode()) || response.getLastStatus() == null){
//            return AjaxResult.error(response.getRespMsg());
//        }
//        if(PaymentStatus.SUCCESS.getCode() == Integer.parseInt(response.getLastStatus())){
//            return AjaxResult.success();
//        }else{
//            if("Success".equals(response.getRespMsg())){
//                return AjaxResult.error("支付状态查询成功");
//            }
//            return AjaxResult.error(response.getRespMsg());
//        }
//    }

    public AjaxResult easylinkMallQuery(ShopOrder shopOrder) {
        ElmallQueryResponse response = elmallPayTools.payQuery(shopOrder);
        if (response == null) {
            return AjaxResult.error("渠道通讯失败");
        }
        if (!"00".equals(response.getRespCode()) || response.getPaymentResult() == null) {
            return AjaxResult.error("交易查询失败 " + response.getRespMsg());
        }

        if (EasylinkMallPaymentStatus.SUCCESS.getCode().equals(response.getPaymentResult())) {
            return AjaxResult.success();
        } else {
            if ("00".equals(response.getRespCode())) {
                return AjaxResult.error("支付状态查询成功");
            }
            return AjaxResult.error(response.getRespMsg());
        }
    }

    public AjaxResult umfQuery(ShopOrder shopOrder){
        umfApi.getQueries().setUmfToken(umfTokenTools.getUmfToken());
        QueryOrderResponse queryResponse = umfApi.getQueries().queryOrder(shopOrder.getOutOrderId());
        if(queryResponse.isSuccess() && PaymentState.TRADE_SUCCESS.equals(queryResponse.getPayment().getState())){
            return AjaxResult.success();
        }else {
            return AjaxResult.error(queryResponse.getRetMsg());
        }
    }

    public AjaxResult umDomesticQuery(ShopOrder shopOrder){
        AjaxResult queryResult = umfDomesticTools.query(shopOrder);
        if(queryResult.isSuccess()){
            return AjaxResult.success();
        }else {
            logger.info("pay query fail : " + queryResult);
            return queryResult;
        }
    }

}
