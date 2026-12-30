package com.ruoyi.quartz.task;

import com.ruoyi.common.core.redis.CacheUtil;
import com.ruoyi.common.enums.MessageTypeEnum;
import com.ruoyi.common.enums.NeedUnFreezeEnum;
import com.ruoyi.erp.common.constant.CacheKeyConstant;
import com.ruoyi.model.domain.ErpAccountChangeHistory;
import com.ruoyi.erp.service.IErpAccountChangeHistoryService;
import com.ruoyi.shop.common.enums.ConfirmStatusEnum;
import com.ruoyi.shop.common.enums.OrderSettlementStatusEnum;
import com.ruoyi.shop.common.enums.OrderStatusEnum;
import com.ruoyi.shop.common.enums.RefundTypeEnum;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.shop.handler.AccountChangeHandler;
import com.ruoyi.shop.service.IShopIntegrationChangeHistoryService;
import com.ruoyi.shop.service.IShopOrderService;
import com.ruoyi.shop.tools.NotifyMessageTools;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

/**
 * 当超过7天退款期，要自动完成订单，计算积分佣金等
 * 代发货、已发货的订单
 */
@Component("AutocompleteOrdersTask")
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class AutocompleteOrdersTask {

    private static final Logger LOGGER = LoggerFactory.getLogger(AutocompleteOrdersTask.class);

    private final IErpAccountChangeHistoryService erpAccountChangeHistoryService;
//    private final ISysConfigService sysConfigService;
    private final AccountChangeHandler accountChangeHandler;
    private final IShopOrderService shopOrderService;
    private final IShopIntegrationChangeHistoryService shopIntegrationChangeHistoryService;
//    private final CommonHandler commonHandler;
    private final NotifyMessageTools messageTools;


    public void autocompleteOrders() {

        LOGGER.info("====================autocompleteOrders begin==========================");
        List<ShopOrder> shopOrderList = shopOrderService.getRefundPeriod();
        if(shopOrderList.size()>0) {
            for (ShopOrder shopOrder : shopOrderList) {
                if (shopOrder.getRefundType() == null) {
                    this.handleOrderFinished(shopOrder);
                }
            }
        }
        LOGGER.info("====================autocompleteOrders end==========================");
    }

    private void handleOrderFinished(ShopOrder shopOrder) {
        Date now = new Date();
        shopOrder.setModifyTime(now);
        shopOrder.setCompleteTime(now);
        shopOrder.setStatus(OrderStatusEnum.SUCCESS.getCode());
        shopOrder.setConfirmStatus(ConfirmStatusEnum.Y.getCode());
        boolean isUpdate = shopOrderService.updateById(shopOrder);
        if(isUpdate) {
            //解冻这笔订单的佣金
            this.accountBalanceUnfreeze(shopOrder);
            // 添加积分
            shopIntegrationChangeHistoryService.shopRebate(shopOrder);
        }

        //发送通知
        messageTools.sendOrderMessage(shopOrder, MessageTypeEnum.ORDER_PAYMENT.getCode());
    }


    /**
     * 分銷商佣金解凍
     * ① 查出订单的需要解冻的流水记录
     * ② 根据流水记录的原始单编号获取响应订单
     * a)
     * 1、将分销商的冻结金额转到可用金额，所转金额为流水记录的分润
     * 2、将对应流水的 是否需要解冻状态设为 false
     * 3、设置对应流水的分销商利润状态 为收入
     */
    private void accountBalanceUnfreeze(ShopOrder shopOrder) {
        // TODO: 2022/3/21  加分布式锁 解冻佣金

        LOGGER.info("----------------------------------- AutocompleteOrdersTask accountBalanceUnfreeze BEGIN -----------------------------------");
        try{
            CacheUtil.getLock(CacheKeyConstant.REFUN_PERIOD_COMMISSION + shopOrder.getId());
            ErpAccountChangeHistory queryForm = new ErpAccountChangeHistory();
            queryForm.setIsNeedUnfreeze(NeedUnFreezeEnum.NEED.getCode());
            queryForm.setOriginalNo(shopOrder.getOrderSn());
            List<ErpAccountChangeHistory> needUnfreezeList = this.erpAccountChangeHistoryService.getErpAccountChangeHistoryList(queryForm);
//            Date now = new Date();
            for (ErpAccountChangeHistory record : needUnfreezeList) {
                //获取未结算的流水
                //ShopOrder order = this.shopOrderService.getByOrderSnWaitingSettle(record.getOriginalNo());
                ShopOrder order = this.shopOrderService.getByOrderSn(record.getOriginalNo());
                if (order == null) {
                    LOGGER.warn("----------------------------------- 找不到订单，原始单号为：" + record.getOriginalNo());
                    continue;
                }
                // ① 解冻
                boolean isPartRefund = order.getRefundType() != null && order.getRefundType() != RefundTypeEnum.RETURN_ALL.getCode().intValue();
                this.accountChangeHandler.unfreeze(record, isPartRefund);
                // ② 结算状态设为：已结算
                order.setSettlementStatus(OrderSettlementStatusEnum.SETTLED.getCode());
                order.setSettleTime(new Date());
                this.shopOrderService.updateById(order);
            }
        } catch (Exception e) {
//            System.err.println(e);
            LOGGER.error(e.toString());
        } finally {
            CacheUtil.unlock(CacheKeyConstant.REFUN_PERIOD_COMMISSION + shopOrder.getId());
        }
        LOGGER.info("----------------------------------- AutocompleteOrdersTask accountBalanceUnfreeze END -----------------------------------");
    }
}
