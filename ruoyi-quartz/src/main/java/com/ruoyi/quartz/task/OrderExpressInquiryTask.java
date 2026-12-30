package com.ruoyi.quartz.task;

import com.ruoyi.erp.common.enums.DeliveryEnums;
import com.ruoyi.kuaidi100.enums.StateEnums;
import com.ruoyi.kuaidi100.model.KuaidiResponse;
import com.ruoyi.shop.common.enums.OrderSignStatusEnum;
import com.ruoyi.shop.common.enums.OrderStatusEnum;
import com.ruoyi.shop.common.enums.WarehouseTypeEnum;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.shop.domain.ShopOrderDelivery;
import com.ruoyi.shop.handler.KuaidiHandler;
import com.ruoyi.shop.model.ShopOrderDeliveryDetail;
import com.ruoyi.shop.service.IShopOrderDeliveryService;
import com.ruoyi.shop.service.IShopOrderService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

@Component("OrderExpressInquiryTask")
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class OrderExpressInquiryTask {

    private static Logger log = LoggerFactory.getLogger(OrderExpressInquiryTask.class);

    private final IShopOrderService shopOrderService;

    private final IShopOrderDeliveryService shopOrderDeliveryService;

    private final KuaidiHandler kuaidiHandler;

    public void orderExpressInquiry() {
        log.info("====================orderExpressInquiry begin==========================");
        List<KuaidiResponse> kuaidiResponseList;
        Integer count;
        Date now = new Date();
        List<ShopOrderDeliveryDetail> shopOrderDeliveryDetailList = shopOrderDeliveryService.getByDeliVeryStatus(DeliveryEnums.SHIPPED.getCode());
        for(ShopOrderDeliveryDetail shopOrderDeliveryDetail : shopOrderDeliveryDetailList){
            ShopOrder shopOrder = shopOrderDeliveryDetail.getShopOrder();
            if(WarehouseTypeEnum.BONDED.getCode().equals(shopOrder.getWarehouseType())){
                continue;
            }
            if(StringUtils.isEmpty(shopOrderDeliveryDetail.getWaybillNumber())){
                continue;
            }
            kuaidiResponseList = kuaidiHandler.doPost(shopOrderDeliveryDetail,"asc");
            if(kuaidiResponseList == null || kuaidiResponseList.size() == 0){
                continue;
            }
            count = 0;
            for(KuaidiResponse kuaidiResponse:kuaidiResponseList){
                if(StringUtils.isNotEmpty(kuaidiResponse.getStatus()) && "200".equals(kuaidiResponse.getStatus())){
                    if(StateEnums.SIGN_FOR.getCode().toString().equals(kuaidiResponse.getState())){
                        count ++;
                    }
                }
            }
            if(count > 0 && count.equals(kuaidiResponseList.size())){
                shopOrder.setSignStatus(OrderSignStatusEnum.FINISH.getCode());
                shopOrder.setStatus(OrderStatusEnum.RECEIVED.getCode());
                shopOrder.setReceiveTime(now);
                this.shopOrderService.updateById(shopOrder);
                //更新发货单信息
                ShopOrderDelivery shopOrderDelivery = shopOrderDeliveryDetail;
                shopOrderDelivery.setDeliveryStatus(DeliveryEnums.RECEIVED.getCode());
                shopOrderDelivery.setUpdateTime(now);
                this.shopOrderDeliveryService.updateById(shopOrderDelivery);
            }else if(count > 0 && !count.equals(kuaidiResponseList.size()) && OrderSignStatusEnum.PART.getCode().equals(shopOrder.getSignStatus())) {
                shopOrder.setSignStatus(OrderSignStatusEnum.PART.getCode());
                this.shopOrderService.updateById(shopOrder);
            }
        }
        log.info("====================orderExpressInquiry end==========================");
    }
}
