package com.ruoyi.quartz.task;

import com.ruoyi.common.constant.SystemConfigConstant;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.shop.common.enums.IntegrationChangeType;
import com.ruoyi.shop.common.enums.OrderStatusEnum;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.shop.handler.CancelOrderHandler;
import com.ruoyi.shop.service.IShopIntegrationChangeHistoryService;
import com.ruoyi.shop.service.IShopOrderService;
import com.ruoyi.shop.tools.CouponTools;
import com.ruoyi.system.service.ISysConfigService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

//银行汇款订单超过XXX小时，订单自动取消
@Component("OrderBankTimeoutCancelTask")
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class OrderBankTimeoutCancelTask {

    private static Logger log = LoggerFactory.getLogger(OrderBankTimeoutCancelTask.class);

    private final IShopOrderService shopOrderService;

    private final ISysConfigService sysConfigService;

    private final CancelOrderHandler cancelOrderHandler;

    private final IShopIntegrationChangeHistoryService shopIntegrationChangeHistoryService;

    private final CouponTools couponTools;

    public void orderTimeoutFinish() {
        log.info("====================orderTimeoutFinish begin==========================");
        List<ShopOrder> shopOrderList = shopOrderService.getBankPayOrder();
        Date time = DateUtils.addHours(new Date(),-Integer.parseInt(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.BANK_ORDER_MAX_TIME)));
        for(ShopOrder shopOrder : shopOrderList){
            if(shopOrder.getPaymentTime().compareTo(time) == -1){
                //回滚库存
                cancelOrderHandler.handle(shopOrder);
                shopOrder.setModifyTime(new Date());
                shopOrder.setStatus(OrderStatusEnum.CANCEL.getCode());
                shopOrderService.updateById(shopOrder);
                //返回积分
                shopIntegrationChangeHistoryService.shopConsume(shopOrder, IntegrationChangeType.ADD.getCode());
                //回退优惠券
                couponTools.refundCoupon(shopOrder);
            }
        }
        log.info("====================orderTimeoutFinish end==========================");
    }
}
