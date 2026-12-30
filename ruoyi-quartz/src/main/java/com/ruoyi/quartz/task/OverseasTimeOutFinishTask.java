package com.ruoyi.quartz.task;

import com.ruoyi.common.enums.MessageTypeEnum;
import com.ruoyi.common.enums.NeedUnFreezeEnum;
import com.ruoyi.model.domain.ErpAccountChangeHistory;
import com.ruoyi.erp.service.IErpAccountChangeHistoryService;
import com.ruoyi.shop.common.enums.*;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.shop.domain.ShopOrderReturnApply;
import com.ruoyi.shop.handler.AccountChangeHandler;
import com.ruoyi.shop.handler.CommonHandler;
import com.ruoyi.shop.service.*;
import com.ruoyi.shop.tools.NotifyMessageTools;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.time.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import java.util.Date;
import java.util.List;


/**
 * 海外仓已收货状态订单自动完成
 */
@Component("OverseasTimeOutFinishTask")
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class OverseasTimeOutFinishTask {
    private static final Logger LOGGER = LoggerFactory.getLogger(OverseasTimeOutFinishTask.class);

    private final IErpAccountChangeHistoryService erpAccountChangeHistoryService;
    private final AccountChangeHandler accountChangeHandler;
    private final IShopOrderService shopOrderService;
    private final IShopIntegrationChangeHistoryService shopIntegrationChangeHistoryService;
    @Qualifier("shopOrderRefundApplyService")
    private final IShopOrderReturnApplyService shopOrderRefundApplyService;
    private final CommonHandler commonHandler;
    private final NotifyMessageTools messageTools;


    public void overseasTimeOutFinish() {

        LOGGER.info("====================overseasTimeOutFinish begin==========================");

        List<ShopOrder> shopOrderList = shopOrderService.getByReceivedOfOverseas();
        for (ShopOrder shopOrder : shopOrderList) {
            // 非退款：直接已完成
            // 退款 且为部分退：部分退完成才可以完成
            if (shopOrder.getRefundType() == null) {
                this.handleOrderFinished(shopOrder);
            } else {
                if (shopOrder.getRefundType() == RefundTypeEnum.RETURN_PARTIAL.getCode().intValue()) {
                    Boolean isPartRefundFinish = this.isPartRefundFinish(shopOrder);
                    if (isPartRefundFinish != null && isPartRefundFinish) {
                        this.handleOrderFinished(shopOrder);
                    }
                }
            }
        }
        this.accountBalanceUnfreeze();
        LOGGER.info("====================overseasTimeOutFinish end==========================");
    }

    private void handleOrderFinished(ShopOrder shopOrder) {
        Date now = new Date();
        shopOrder.setModifyTime(now);
        shopOrder.setCompleteTime(now);
        shopOrder.setStatus(OrderStatusEnum.SUCCESS.getCode());
        shopOrder.setConfirmStatus(ConfirmStatusEnum.Y.getCode());
        shopOrderService.updateById(shopOrder);
        // 添加积分
        shopIntegrationChangeHistoryService.shopRebate(shopOrder);

        //发送通知
        messageTools.sendOrderMessage(shopOrder, MessageTypeEnum.ORDER_PAYMENT.getCode());
    }




    /**
     * 判断部分退款是否完成
     */
    private Boolean isPartRefundFinish(ShopOrder order) {
        ShopOrderReturnApply returnApply = this.shopOrderRefundApplyService.getByOrderId(order.getId());
        if (returnApply == null) {
            LOGGER.warn("----------------------------------- 找不到退款单，原始单号为：" + order.getOrderSn());
            return null;
        }
        return returnApply.getStatus() == RefundStatusEnum.REFUND_SUCCESS.getCode();
    }

    /**
     * 分銷商佣金解凍
     * ① 查出所有需要解冻的流水记录
     * ② 根据流水记录的原始单编号获取响应订单，并判断该订单是否超过所设置的可退款日期
     * a) 超过：
     * 1、将分销商的冻结金额转到可用金额，所转金额为流水记录的分润
     * 2、将对应流水的 是否需要解冻状态设为 false
     * 3、设置对应流水的分销商利润状态 为收入
     */
    private void accountBalanceUnfreeze() {
        LOGGER.info("----------------------------------- OverseasTimeOutFinishTask accountBalanceUnfreeze BEGIN -----------------------------------");

        int approvalRefundDay = this.commonHandler.getApprovalRefundDay(true);

        ErpAccountChangeHistory queryForm = new ErpAccountChangeHistory();
        queryForm.setIsNeedUnfreeze(NeedUnFreezeEnum.NEED.getCode());
        List<ErpAccountChangeHistory> needUnfreezeList = this.erpAccountChangeHistoryService.getErpAccountChangeHistoryList(queryForm);

        Date now = new Date();
        for (ErpAccountChangeHistory record : needUnfreezeList) {

            ShopOrder order = this.shopOrderService.getByOrderSn(record.getOriginalNo());
            if (order == null) {
                LOGGER.warn("----------------------------------- 找不到订单，原始单号为：" + record.getOriginalNo());
                continue;
            }

            boolean isNeedUnfreeze = false;
            if (order.getSourceType() == SourceTypeEnum.OFFLINE.getCode().intValue()) {
                if (order.getIsDailySettlement() == DailySettlementStatusEnum.Y.getCode().intValue()) {
                    isNeedUnfreeze = true;
                }
            } else {
                // 将收货时间改为取支付时间
                if (order.getPaymentTime() != null) {
                    Date targetDate = DateUtils.addDays(order.getPaymentTime(), approvalRefundDay);
                    // 判断当前日期是否在 确认收货日期 + 可退款天数 的后面
                    if (now.after(targetDate)) {
                        isNeedUnfreeze = true;
                    }
                }
            }
            if (isNeedUnfreeze) {
                // ① 解冻
                boolean isPartRefund = order.getRefundType() != null && order.getRefundType() != RefundTypeEnum.RETURN_ALL.getCode().intValue();
                this.accountChangeHandler.unfreeze(record, isPartRefund);

                // ② 结算状态设为：已结算
                order.setSettlementStatus(OrderSettlementStatusEnum.SETTLED.getCode());
                order.setSettleTime(new Date());
                this.shopOrderService.updateById(order);
            }

        }

        LOGGER.info("----------------------------------- OverseasTimeOutFinishTask accountBalanceUnfreeze END -----------------------------------");
    }

}
