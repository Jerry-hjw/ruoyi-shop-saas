package com.ruoyi.quartz.task;

import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.shop.handler.QueryOrderHandle;
import com.ruoyi.shop.service.IShopOrderService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 查询支付状态为代付款的订单的渠道回调
 */
@Component("QueryOrderTask")
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class QueryOrderTask {

    private static final Logger LOGGER = LoggerFactory.getLogger(QueryOrderTask.class);
    private final IShopOrderService shopOrderService;
    private final QueryOrderHandle queryOrderHandle;

    public void queryOrder() {

        LOGGER.info("====================queryOrder begin==========================");

       List<ShopOrder> shopOrderList = shopOrderService.getListByPayType();
       for(ShopOrder shopOrder : shopOrderList){
           queryOrderHandle.handle(shopOrder);
       }
        LOGGER.info("====================queryOrder end==========================");
    }


}
