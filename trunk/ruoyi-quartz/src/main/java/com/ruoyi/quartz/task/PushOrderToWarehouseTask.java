package com.ruoyi.quartz.task;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.ruoyi.shop.common.enums.OrderStatusEnum;

import com.ruoyi.shop.domain.ShopOrder;

import com.ruoyi.shop.handler.CustomsHandler;
import com.ruoyi.shop.service.IShopOrderService;

import lombok.RequiredArgsConstructor;

/**
 * 保税仓推单到仓库 定时任务
 * @author iven.zheng
 *
 */
@Component("PullOrderToWarehouseTask")
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class PushOrderToWarehouseTask {

    private static Logger LOGGER = LoggerFactory.getLogger(PushOrderToWarehouseTask.class);


    private final IShopOrderService shopOrderService;
	private final CustomsHandler customsHandler;

    public void pushOrderToWarehouse() {

        LOGGER.info("====================pushOrderToWarehouse begin==========================");
        
        
        List<ShopOrder> shopOrderList = shopOrderService.findBondedWarehouseOrderToPush();
        LOGGER.info("there are " + (shopOrderList == null ? 0 : shopOrderList.size()) + " orders ready to be pushed...");
        for (ShopOrder shopOrder : shopOrderList) {
        	LOGGER.info("ready to push order: " + shopOrder.getOrderSn() + " status: + " + OrderStatusEnum.convert(shopOrder.getStatus()).getName());
        	customsHandler.pushOrder(shopOrder);
        }

        LOGGER.info("====================pushOrderToWarehouse end==========================");
    }

}
