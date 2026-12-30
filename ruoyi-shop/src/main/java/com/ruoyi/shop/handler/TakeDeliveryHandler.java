package com.ruoyi.shop.handler;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.DLock;
import com.ruoyi.common.enums.*;
import com.ruoyi.erp.common.constant.CacheKeyConstant;
import com.ruoyi.erp.common.enums.TakeDeliveryStatusEnums;
import com.ruoyi.model.domain.ErpAccount;
import com.ruoyi.model.domain.ErpAccountChangeHistory;
import com.ruoyi.model.domain.ErpTakeDeliveryRecord;
import com.ruoyi.erp.service.IErpAccountChangeHistoryService;
import com.ruoyi.erp.service.IErpAccountService;
import com.ruoyi.erp.service.IShopTakeDeliveryRecordService;
import com.ruoyi.shop.common.enums.OrderSettlementStatusEnum;
import com.ruoyi.shop.common.enums.RefundStatusEnum;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.shop.domain.ShopOrderItem;
import com.ruoyi.shop.domain.ShopOrderReturnApply;
import com.ruoyi.shop.service.IShopOrderItemService;
import com.ruoyi.shop.service.IShopOrderReturnApplyService;
import com.ruoyi.shop.service.IShopOrderService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component
public class TakeDeliveryHandler extends Handler {

    private final Logger logger = LoggerFactory.getLogger(TakeDeliveryHandler.class);

    private final IShopOrderItemService shopOrderItemService;
    private final IShopTakeDeliveryRecordService shopTakeDeliveryRecordService;
    private final IShopOrderReturnApplyService shopOrderReturnApplyService;

    private final IErpAccountService erpAccountService;
    private final IErpAccountChangeHistoryService erpAccountChangeHistoryService;
    private final AccountChangeHandler accountChangeHandler;
    private final IShopOrderService shopOrderService;

    /**
     * 解冻分销商利润
     */
    @DLock(key = CacheKeyConstant.ACCOUNT_CHANGE)
    @Transactional(rollbackFor=RuntimeException.class)
    public void unfreezeDistributorProfit(ShopOrder order) {

        // ① 判断是否全部提取
        boolean isTakeAll = this.isTakeAll(order);

        // ② 全部提取则解冻
        if (isTakeAll) {
            this.unfreeze(order);
        }

    }

    /**
     * 判断是否全部提取
     */
    public boolean isTakeAll(ShopOrder order) {
        boolean isFinish=true;
        List<ShopOrderItem> orderItemList = this.shopOrderItemService.getOrderItemListByOrderId(order.getId());
        for (ShopOrderItem orderItem : orderItemList) {
            if (orderItem.getProductQuantity()>orderItem.getProductDeliveryQty()+orderItem.getProductReturnQty())  {
                isFinish=false;
                break;
            }
        }

        if (isFinish){
            LambdaQueryWrapper<ErpTakeDeliveryRecord> queryWrapper=new LambdaQueryWrapper<>();
            queryWrapper.eq(ErpTakeDeliveryRecord::getOrderId, order.getId())
                        .eq(ErpTakeDeliveryRecord::getStatus, TakeDeliveryStatusEnums.TO_WRITTEN_OFF.getCode());
            int recoredQty = this.shopTakeDeliveryRecordService.count(queryWrapper);
            if (recoredQty>0){
                isFinish=false;
            }else{
                LambdaQueryWrapper<ShopOrderReturnApply> queryWrapper1=new LambdaQueryWrapper<>();
                queryWrapper1.eq(ShopOrderReturnApply::getOrderId, order.getId())
                             .in(ShopOrderReturnApply::getStatus, RefundStatusEnum.REVIEW_PASS.getCode(),
                                     RefundStatusEnum.PRODUCT_RETURN.getCode(),
                                     RefundStatusEnum.PENDING_REFUND.getCode());
                recoredQty=this.shopOrderReturnApplyService.count(queryWrapper1);
                if (recoredQty>0){
                    isFinish=false;
                }
            }
        }

        return isFinish;
    }
//    private boolean isTakeAll(ShopOrder order, List<ErpTakeDeliveryItem> currentTakeDeliveryItemList) {
//        int totalCount = 0;
//        List<ShopOrderItem> orderItemList = this.shopOrderItemService.getOrderItemListByOrderId(order.getId());
//        for (ShopOrderItem orderItem : orderItemList) {
//            if (orderItem.getProductQuantity() != null) {
//                totalCount += orderItem.getProductQuantity();
//            }
//        }
//
//        int currentTakeCount = 0;
//        if (currentTakeDeliveryItemList != null && currentTakeDeliveryItemList.size() > 0) {
//            for (ErpTakeDeliveryItem currentTakeItem : currentTakeDeliveryItemList) {
//                if (currentTakeItem.getCount() != null) {
//                    currentTakeCount += currentTakeItem.getTakeCount();
//                }
//            }
//        }
//
//        int hadTakenCount = 0;
//        List<ErpTakeDeliveryItem> hadTakenItemList = this.shopTakeDeliveryItemService.list(new LambdaQueryWrapper<ErpTakeDeliveryItem>()
//                .eq(ErpTakeDeliveryItem::getOrderId, order.getId())
//                .eq(ErpTakeDeliveryItem::getStatus, TakeDeliveryStatusEnums.WRITTEN_OFF.getCode())
//        );
//        if (hadTakenItemList != null && hadTakenItemList.size() > 0) {
//            for (ErpTakeDeliveryItem hadTakenItemItem : hadTakenItemList) {
//                if (hadTakenItemItem.getCount() != null) {
//                    hadTakenCount += hadTakenItemItem.getTakeCount();
//                }
//            }
//        }
//
//        int returnCount = 0;
//        ShopOrderReturnApply returnApply = this.shopOrderReturnApplyService.getByOrderId(order.getId());
//        if (returnApply != null) {
//            List<ShopPortionReturnProduct> returnItemList = this.shopPortionReturnProductService.getPortionReturnProductListByApplyId(returnApply.getId());
//            if (returnItemList != null && returnItemList.size() > 0) {
//                for (ShopPortionReturnProduct returnItem : returnItemList) {
//                    if (returnItem.getProductCount() != null) {
//                        returnCount += returnItem.getProductCount();
//                    }
//                }
//            }
//        }
//
//        int canTakeCount = totalCount - returnCount - hadTakenCount;
//        logger.info("~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~totalCount: " + totalCount);
//        logger.info("~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~returnCount: " + returnCount);
//        logger.info("~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~hadTakenCount: " + hadTakenCount);
//        logger.info("~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~");
//        logger.info("~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~canTakeCount: " + canTakeCount);
//        logger.info("~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~currentTakeCount: " + currentTakeCount);
//
//        //  全部提：能提的 == 当前提的
//        return canTakeCount == currentTakeCount;
//    }
    /**
     * 解冻
     */
    public void unfreeze(ShopOrder order) {
        BigDecimal distributorProfit = order.getDistributorProfit() == null ? BigDecimal.ZERO : order.getDistributorProfit();
        BigDecimal distributorProfitSecond = order.getSecondDistributorProfit() == null ? BigDecimal.ZERO : order.getSecondDistributorProfit();
        logger.info("~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~distributorProfit: " + distributorProfit);

        BigDecimal unfreezeDistributorProfit;
        ErpAccount distributorAccount;
        if (distributorProfit.signum() > 0 && order.getDistributorId() != null) {
            // 计算需解冻金额

            unfreezeDistributorProfit = this.calculateUnfreezeDistributorProfit(order, 1);
            logger.info("~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~unfreezeDistributorProfit: " + unfreezeDistributorProfit.toString());
            // 解冻处理
            distributorAccount = this.erpAccountService.getDistributorAccountById(order.getDistributorId());
            this.handleUnfreeze(order, distributorAccount, unfreezeDistributorProfit);
        }
        if (distributorProfitSecond.signum() > 0 && order.getSecDistributorId() != null) {
            // 计算需解冻金额
            unfreezeDistributorProfit = this.calculateUnfreezeDistributorProfit(order, 2);
            logger.info("~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~second unfreezeDistributorProfit: " + unfreezeDistributorProfit.toString());
            // 解冻处理
            distributorAccount = this.erpAccountService.getDistributorAccountById(order.getSecDistributorId());
            this.handleUnfreeze(order, distributorAccount, unfreezeDistributorProfit);
        }
    }

    private BigDecimal calculateUnfreezeDistributorProfit(ShopOrder order, Integer distributorRank) {
        BigDecimal totalUnfreezeDistributorProfit = BigDecimal.ZERO;

        List<ShopOrderItem> orderItemList = this.shopOrderItemService.getOrderItemListByOrderId(order.getId());
        for (ShopOrderItem orderItem : orderItemList) {
            BigDecimal unfreezeDistributorProfit;
            BigDecimal distributorItemProfit;
            BigDecimal returnDistributorItemProfit;
            if (distributorRank == 1) {
                distributorItemProfit = orderItem.getDistributorProfit() == null ? BigDecimal.ZERO : orderItem.getDistributorProfit();
                returnDistributorItemProfit = orderItem.getReturnDistributorProfit() == null ? BigDecimal.ZERO : orderItem.getReturnDistributorProfit();
            } else {
                distributorItemProfit = orderItem.getSecondDistributorProfit() == null ? BigDecimal.ZERO : orderItem.getSecondDistributorProfit();
                returnDistributorItemProfit = orderItem.getReturnSecondDistributorProfit() == null ? BigDecimal.ZERO : orderItem.getReturnSecondDistributorProfit();
            }
            unfreezeDistributorProfit = distributorItemProfit.subtract(returnDistributorItemProfit);
            totalUnfreezeDistributorProfit = totalUnfreezeDistributorProfit.add(unfreezeDistributorProfit);
        }

        return totalUnfreezeDistributorProfit;
    }

    /**
     * 解冻处理
     */
    private void handleUnfreeze(ShopOrder order, ErpAccount distributorAccount, BigDecimal unfreezeProfit) {

        if (distributorAccount != null) {
            logger.warn("----------------------------Distributor Account ID: " + distributorAccount.getId());
            logger.warn("----------------------------Distributor Frozen Balance: " + distributorAccount.getFrozenBalance().toString());
            logger.warn("----------------------------Unfreeze Profit: " + unfreezeProfit.toString());
            if (distributorAccount.getFrozenBalance().compareTo(unfreezeProfit) >= 0) {

                // 1、解冻 并 构建流水
                // 分销商账户 解冻 支出流水
                ErpAccountChangeHistory unfreezeDisburseRecord = this.accountChangeHandler.createRecord(distributorAccount, unfreezeProfit.negate(),
                        SubAccountTypeEnum.FROZEN_BALANCE.getCode(), ProjectEnum.UNFREEZE.getCode(), OriginalOrderTypeEnum.ORDER.getCode(),
                        order.getOrderSn(), NeedUnFreezeEnum.NOT_NEED.getCode());

                // 2、分销商账户 解冻 存入流水
                ErpAccountChangeHistory unfreezeDepositRecord = this.accountChangeHandler.createRecord(distributorAccount, unfreezeProfit,
                        SubAccountTypeEnum.AVAILABLE_BALANCE.getCode(), ProjectEnum.UNFREEZE.getCode(), OriginalOrderTypeEnum.ORDER.getCode(),
                        order.getOrderSn(), NeedUnFreezeEnum.NOT_NEED.getCode(), DistributorProfitStatusEnum.INCOME.getCode());

                // 3、设置不需要解冻（定时任务就不会解冻）
                ErpAccountChangeHistory accountChangeHistory = this.erpAccountChangeHistoryService.getOne(new LambdaQueryWrapper<ErpAccountChangeHistory>()
                        .eq(ErpAccountChangeHistory::getAccountId, distributorAccount.getId())
                        .eq(ErpAccountChangeHistory::getOriginalOrderType, OriginalOrderTypeEnum.ORDER.getCode())
                        .eq(ErpAccountChangeHistory::getOriginalNo, order.getOrderSn())
                        .eq(ErpAccountChangeHistory::getIsNeedUnfreeze, NeedUnFreezeEnum.NEED.getCode()));
                if (accountChangeHistory != null) {
                    accountChangeHistory.setIsNeedUnfreeze(NeedUnFreezeEnum.NOT_NEED.getCode());
                    this.erpAccountChangeHistoryService.updateById(accountChangeHistory);
                }


                // 4、设置订单【清算状态】为：已结算
                order.setSettlementStatus(OrderSettlementStatusEnum.SETTLED.getCode());
                order.setSettleTime(new Date());

                // 5、持久化
                this.erpAccountChangeHistoryService.save(unfreezeDisburseRecord);
                this.erpAccountChangeHistoryService.save(unfreezeDepositRecord);
                this.erpAccountService.updateById(distributorAccount);
                this.shopOrderService.updateById(order);

            } else {
                logger.warn("-----------------------------------------------------------------------------");
                logger.warn("-----------------------------------------------------------------------------");
                logger.warn("------------------------分销商冻结余额小于解冻金额------------------------ 分销商ACCOUNT ID：" + distributorAccount.getId());
                logger.warn("-----------------------------------------------------------------------------");
                logger.warn("-----------------------------------------------------------------------------");
            }
        }

    }
}




