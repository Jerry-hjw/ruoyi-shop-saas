package com.ruoyi.quartz.task;

import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.shop.common.enums.OrderStatusEnum;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.shop.handler.ApplyToCustomsHandle;
import com.ruoyi.shop.service.IShopOrderService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 支付报关查询
 */
@Component("UmfTask")
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class UmfTask {

    private static final Logger logger = LoggerFactory.getLogger(UmfTask.class);

    private final IShopOrderService shopOrderService;
    private final ApplyToCustomsHandle applyToCustomsHandle;

    /**
     * 定时轮询报关中状态的, 联动支付的订单
     */
    public void customsQuery() {
        logger.info("==================== UmfTask customsQuery Job Begin ====================");
        List<ShopOrder> shopOrderList = this.shopOrderService.getByApplyToCustomsState();
        AjaxResult result;
        for (ShopOrder shopOrder : shopOrderList) {
            try {
                result = applyToCustomsHandle.handle(shopOrder);
                if (result != null && !result.isSuccess()
                        && !shopOrder.getStatus().equals(OrderStatusEnum.SUCCESS.getCode())
                        && !shopOrder.getStatus().equals(OrderStatusEnum.REFUNDED_MONEY.getCode())
                        && !shopOrder.getStatus().equals(OrderStatusEnum.CANCEL.getCode())
                        && !shopOrder.getStatus().equals(OrderStatusEnum.SHIPPED.getCode())) {

                    logger.info(shopOrder.getOrderSn() + "  " + result);
                }
            } catch (Exception e) {
                logger.info(ExceptionUtils.getStackTrace(e));
            }
        }
        logger.info("==================== UmfTask customsQuery Job End ====================");
    }


}
