package com.ruoyi.quartz.task;

import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.pay.sdk.umf.core.UmfApi;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.shop.handler.QueryCustomsHandle;
import com.ruoyi.shop.service.IShopOrderService;
import com.ruoyi.shop.tools.UmfTokenTools;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 查询支付状态为代付款的订单支付报关
 */
@Component("PaymentApplyToCustomsTask")
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class PaymentApplyToCustomsTask {

    private static final Logger logger = LoggerFactory.getLogger(PaymentApplyToCustomsTask.class);

    private final IShopOrderService shopOrderService;
    private final UmfApi umfApi;
    private final UmfTokenTools umfTokenTools;
    private final QueryCustomsHandle queryCustomsHandle;

    /**
     * 自动支付报关定时任务
     * systemConfigService.getSystemConfig("automatic.payment.and.declaration")
     * <p>
     * 查询已支付, 未支付报关|支付报关失败、保税仓的订单, 根据支付方式将其报关
     */
    public void autoPaymentApplyToCustomsJob() {
        logger.info("==================== UmfTask autoPaymentApplyToCustomsJob Job Begin ====================");
        List<ShopOrder> shopOrderList = this.shopOrderService.getByApplyToCustomsStateAndStatus();
        AjaxResult result;
        for (ShopOrder shopOrder : shopOrderList) {
            try {
                result = queryCustomsHandle.handle(shopOrder);
                if (result != null && !result.isSuccess()) {
                    logger.info(shopOrder.getOrderSn() + "  " + result);
                }
            } catch (Exception e) {
                logger.info(ExceptionUtils.getStackTrace(e));
            }
        }
        logger.info("==================== UmfTask autoPaymentApplyToCustomsJob Job End ====================");
    }

}
