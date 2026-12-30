package com.ruoyi.quartz.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.enums.OrderSettingEnums;
import com.ruoyi.shop.common.enums.CouponUpdateType;
import com.ruoyi.shop.common.enums.CouponUseStatus;
import com.ruoyi.shop.common.enums.IntegrationChangeType;
import com.ruoyi.shop.common.enums.OrderStatusEnum;
import com.ruoyi.shop.domain.ShopCouponHistory;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.shop.handler.CancelOrderHandler;
import com.ruoyi.shop.service.IShopCouponHistoryService;
import com.ruoyi.shop.service.IShopCouponService;
import com.ruoyi.shop.service.IShopIntegrationChangeHistoryService;
import com.ruoyi.shop.service.IShopOrderService;
import com.ruoyi.shop.tools.CouponTools;
import com.ruoyi.system.domain.SysConfig;
import com.ruoyi.system.service.ISysConfigService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Component("OrderTimeoutCancellationTask")
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class OrderTimeoutCancellationTask {

    private static Logger log = LoggerFactory.getLogger(OrderTimeoutCancellationTask.class);

    private final IShopOrderService shopOrderService;

    private final ISysConfigService sysConfigService;

    private final CancelOrderHandler cancelOrderHandler;

    private final IShopIntegrationChangeHistoryService shopIntegrationChangeHistoryService;

    private final IShopCouponHistoryService shopCouponHistoryService;

    private final IShopCouponService shopCouponService;

    private final CouponTools couponTools;

    public void orderTimeoutCancellation() {

        log.info("====================orderTimeoutCancellation begin==========================");

        int minute = Integer.parseInt(sysConfigService.getConfigValueByConfigKey(OrderSettingEnums.NORMAL.getCode()));
        Calendar nowTime = Calendar.getInstance();
        nowTime.add(Calendar.MINUTE, -minute);
        Date date = nowTime.getTime();
        List<ShopOrder> shopOrderList = shopOrderService.getTimeoutOrder(date);
        if (shopOrderList.size() > 0) {
            for (ShopOrder shopOrder : shopOrderList) {
                //回滚库存
                cancelOrderHandler.handle(shopOrder);
                shopOrder.setStatus(OrderStatusEnum.CANCEL.getCode());
                shopOrderService.updateById(shopOrder);
                //返回积分
                shopIntegrationChangeHistoryService.shopConsume(shopOrder, IntegrationChangeType.ADD.getCode());
                //回退优惠券
                couponTools.refundCoupon(shopOrder);
            }
        }
        log.info("====================orderTimeoutCancellation end==========================");
    }
}
