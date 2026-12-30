package com.ruoyi.quartz.task;

import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.shop.common.enums.DailySettlementStatusEnum;
import com.ruoyi.shop.common.enums.IsPayAtTheStoreEnum;
import com.ruoyi.shop.common.enums.SaleSettleTypeEnum;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.shop.domain.ShopTakeDeliveryPos;
import com.ruoyi.shop.service.IShopOrderService;
import com.ruoyi.shop.service.IShopTakeDeliveryPosService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Component("OrderDailySettlementTask")
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class OrderDailySettlementTask {

    private static Logger log = LoggerFactory.getLogger(OrderDailySettlementTask.class);

    private final IShopOrderService shopOrderService;

    private final IShopTakeDeliveryPosService shopTakeDeliveryPosService;

    public void orderDailySettlementTask() {
        log.info("====================orderDailySettlementTask begin==========================");
        Date zero = DateUtils.truncate(new Date(),Calendar.DATE);
        List<ShopTakeDeliveryPos> shopTakeDeliveryPosList = shopTakeDeliveryPosService.getListByDailySettlementTime(zero, IsPayAtTheStoreEnum.N.getCode());
        List<ShopOrder> shopOrderList;
        Integer statusN = DailySettlementStatusEnum.N.getCode();
        Integer statusY = DailySettlementStatusEnum.Y.getCode();
        for(ShopTakeDeliveryPos shopTakeDeliveryPos:shopTakeDeliveryPosList){
            shopOrderList = shopOrderService.getListByPosId(shopTakeDeliveryPos.getId(), statusN, SaleSettleTypeEnum.OFFLINE.getCode());
            for(ShopOrder shopOrder : shopOrderList){
                shopOrder.setIsDailySettlement(statusY);
                shopOrder.setDailySettlementTime(zero);
            }
            if(shopOrderList != null && shopOrderList.size()>0){
                shopOrderService.updateBatchById(shopOrderList);
            }
            shopTakeDeliveryPos.setDailySettlementTime(zero);
            shopTakeDeliveryPosService.updateById(shopTakeDeliveryPos);
        }
        log.info("====================orderDailySettlementTask end==========================");
    }
}
