package com.ruoyi.shop.handler;

import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.redis.CacheUtil;
import com.ruoyi.shop.common.constant.CacheKeyConstant;
import com.ruoyi.shop.common.enums.IsPayAtTheStoreEnum;
import com.ruoyi.shop.common.enums.OrderStatusEnum;
import com.ruoyi.shop.common.enums.PayTypeEnum;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.shop.service.IShopOrderService;
import com.ruoyi.shop.tools.*;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;

@Component
public class PayHandle {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private UmfTools umfTools;
    @Autowired
    private UmfDomesticTools umfDomesticTools;
    @Autowired
    private IShopOrderService shopOrderService;
    @Autowired
    private ELmallPayTools elmallPayTools;
    @Autowired
    private SendEmailTools sendEmailTools;
    @Autowired
    private UePayTools uePayTools;
    @Autowired
    private UmsTools umsTools;

    public synchronized AjaxResult handle(ShopOrder shopOrder, Integer payType, String openId, HttpServletRequest request){
        AjaxResult ajaxResult;
        try {
            CacheUtil.getLock(CacheKeyConstant.ALTER_ORDER_FORM + shopOrder.getId());
            //取最新订单数据，如果订单状态不是待付款则返回
            shopOrder = shopOrderService.getById(shopOrder);
            if(!OrderStatusEnum.PENDING_PAYMENT.getCode().equals(shopOrder.getStatus())){
                return AjaxResult.error("该订单已支付或者已取消");
            }

            if (shopOrder.getPaymentTime() != null && shopOrder.getOutOrderId() != null) {
                if (System.currentTimeMillis() - shopOrder.getPaymentTime().getTime() < (30 * 1000)) {
                    return AjaxResult.error("该订单可能存在重复支付，请等30秒后再支付。");
                }
            }

            shopOrder.setPayType(payType);
            shopOrder.setIsPayAtTheStore(IsPayAtTheStoreEnum.N.getCode());
            if (PayTypeEnum.BANK.getCode().equals(payType)) {
                shopOrder.setPaymentTime(new Date());
                ajaxResult = AjaxResult.success("bank");
            } else if (PayTypeEnum.CASH.getCode().equals(payType)) {
                shopOrder.setIsPayAtTheStore(IsPayAtTheStoreEnum.Y.getCode());
                sendEmailTools.sendEmailByBankRemittance(shopOrder);
                shopOrder.setPaymentTime(new Date());
                ajaxResult = AjaxResult.success("cash");
            } else if (PayTypeEnum.CHEQUE.getCode().equals(payType)) {
                shopOrder.setPaymentTime(new Date());
                ajaxResult = AjaxResult.success("cheQue");
            } else if (PayTypeEnum.UMF_DOMESTIC_WX_PUBLIC.getCode().equals(payType)) {
                shopOrder.setPaymentTime(new Date());
                ajaxResult = umfDomesticTools.umfUrl(shopOrder);
            }else if (PayTypeEnum.UEPAY.getCode().equals(payType)) {
                ajaxResult = uePayTools.pay(shopOrder, openId);
            } else if (PayTypeEnum.UMS_DH_WX_PAY.getCode().equals(payType)) {
                shopOrder.setPaymentTime(new Date());
                ajaxResult = umsTools.payWx(shopOrder);
            } else if (PayTypeEnum.UMS_DH_BANK_PAY.getCode().equals(payType)) {
                shopOrder.setPaymentTime(new Date());
                ajaxResult = umsTools.payYun(shopOrder);
            }  else {
                ajaxResult = this.getUrl(shopOrder, payType, request);
            }
            this.updateOrder(shopOrder);
        }catch (Exception e){
            logger.error(ExceptionUtils.getStackTrace(e));
            ajaxResult = AjaxResult.error(e.getMessage());
        }finally {
            CacheUtil.unlock(CacheKeyConstant.ALTER_ORDER_FORM + shopOrder.getId());
        }
        return ajaxResult;
    }

    public void updateOrder(ShopOrder shopOrder){
        shopOrderService.updateById(shopOrder);
    }

    public AjaxResult getUrl(ShopOrder shopOrder, Integer payType, HttpServletRequest request){
        AjaxResult ajaxResult;
        if(PayTypeEnum.UMF_DESK.getCode().equals(payType)){
            ajaxResult = umfTools.umfUrl(shopOrder);
        }else if(PayTypeEnum.UMF_WX_PUBLIC.getCode().equals(payType)){
            ajaxResult = umfTools.umfWxPublic(shopOrder);
        }else{
            //ajaxResult = elPayTools.pay(shopOrder,request);
            ajaxResult = elmallPayTools.pay(shopOrder,request);

        }
        return ajaxResult;
    }


}
