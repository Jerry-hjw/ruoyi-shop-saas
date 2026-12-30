package com.ruoyi.shop.handler;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.DLock;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.enums.IsReturnFreightEnum;
import com.ruoyi.common.enums.OriginalOrderTypeEnum;
import com.ruoyi.erp.common.constant.CacheKeyConstant;
import com.ruoyi.erp.common.enums.DeliveryEnums;
import com.ruoyi.erp.common.enums.StockInStatusEnum;
import com.ruoyi.model.domain.ErpStockIn;
import com.ruoyi.model.domain.ErpStockOut;
import com.ruoyi.model.domain.ErpSupplierAccountChangeHistory;
import com.ruoyi.erp.service.IErpStockInService;
import com.ruoyi.erp.service.IErpStockOutService;
import com.ruoyi.erp.service.IErpSupplierAccountChangeHistoryService;
import com.ruoyi.erp.service.IShopTakeDeliveryItemService;
import com.ruoyi.shop.common.enums.*;
import com.ruoyi.shop.domain.*;
import com.ruoyi.shop.service.*;
import com.ruoyi.shop.tools.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component
public class RefundHandler {

//    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final IShopOrderService shopOrderService;
    private final IShopIntegrationChangeHistoryService iShopIntegrationChangeHistoryService;
    private final IShopMemberService memberService;
    private final UmfTools umfTools;
    private final IShopOrderReturnApplyService shopOrderReturnApplyService;
    private final AccountChangeHandler accountChangeHandler;
    private final IShopOrderDeliveryService shopOrderDeliveryService;
    private final UePayTools uePayTools;
    private final UmsTools umsTools;
    private final UmfDomesticTools umfDomesticTools;
    private final IShopOrderItemService shopOrderItemService;
    private final IShopTakeDeliveryItemService shopTakeDeliveryItemService;
    private final IShopPortionReturnProductService shopPortionReturnProductService;
    private final SupplierAccountChangeHandler supplierAccountChangeHandler;
    private final IErpSupplierAccountChangeHistoryService erpSupplierAccountChangeHistoryService;
    private final TakeDeliveryHandler takeDeliveryHandler;
    private final IErpStockInService erpStockInService;
    private final IErpStockOutService erpStockOutService;
    private final ELmallPayTools elmallPayTools;

    public synchronized AjaxResult handler(String returnApplyId, boolean isRefundShippingAmount, LoginUser loginUser) {
        AjaxResult ajaxResult = AjaxResult.success();
        ShopOrderReturnApply returnApply = shopOrderReturnApplyService.getById(returnApplyId);
        // 判断订单状态
        ShopOrder shopOrder = this.shopOrderService.getById(returnApply.getOrderId());
        shopOrder.setIsReturnFreight(isRefundShippingAmount ? IsReturnFreightEnum.TRUE.getCode() : IsReturnFreightEnum.FALSE.getCode());
        shopOrderService.updateById(shopOrder);
        Integer orderStatus = shopOrder.getStatus();

        if (isExistUnCompleteStockIn(shopOrder.getOrderSn())) {
            return AjaxResult.error("当前订单对应的退货进仓未完成，不能进行退款");
        }

        // 调用渠道退款
        if (PayTypeEnum.UMF_DESK.getCode().equals(shopOrder.getPayType()) ||
                PayTypeEnum.UMF_BANK_CARD.getCode().equals(shopOrder.getPayType()) ||
                PayTypeEnum.UMF_WX_PUBLIC.getCode().equals(shopOrder.getPayType())) {
            ajaxResult = umfTools.umfPayRefund(shopOrder, isRefundShippingAmount);
        }
        // 暂时不处理UPOP支付的退款，UPOP支付的退款现改为跟线下支付一样处理   !!!!!!!!!!
//        else if (PayTypeEnum.EASYLINK.getCode().equals(shopOrder.getPayType()) && !RefundTypeEnum.RETURN_PARTIAL.getCode().equals(shopOrder.getRefundType())) {
//            //如果是支付时间和当前时间是同一天则调用UPOP撤销接口，否则直接跳过
//            if(elmallPayTools.checkTime(shopOrder.getPaymentTime())){
//                if(returnApply.getReturnAmount().compareTo(shopOrder.getPayAmount()) != 0){
//                    return AjaxResult.error("当前金额与退款金额不对应");
//                }
//                ajaxResult = elmallPayTools.refund(shopOrder, returnApplyId);
//            }
//        }
        else if(PayTypeEnum.UMF_DOMESTIC_WX_PUBLIC.getCode().equals(shopOrder.getPayType())){
            if(umfDomesticTools.checkTime(shopOrder.getPaymentTime())){
                ajaxResult = umfDomesticTools.cancel(shopOrder,isRefundShippingAmount);
            }else{
                ajaxResult = umfDomesticTools.generalRefund(shopOrder, isRefundShippingAmount);
            }
        }else if(PayTypeEnum.UEPAY.getCode().equals(shopOrder.getPayType())){
            ajaxResult = uePayTools.refund(shopOrder, returnApplyId);
        }else if(PayTypeEnum.UMS_DH_WX_PAY.getCode().equals(shopOrder.getPayType()) || PayTypeEnum.UMS_DH_BANK_PAY.getCode().equals(shopOrder.getPayType())){
            ajaxResult = umsTools.refund(shopOrder, returnApplyId);
        }

        // 更新订单相关信息
        returnApply = this.updateOrder(shopOrder, returnApplyId, ajaxResult, orderStatus, loginUser);

        if (returnApply != null) {
            // 生成退款流水
            if (shopOrder.getRefundType() == RefundTypeEnum.RETURN_ALL.getCode().intValue()) {
                this.accountChangeHandler.orderRefundErpAccountChangeHistory(shopOrder, isRefundShippingAmount);
                if (shopOrder.getMemberId() != null) {
                    if (shopOrder.getIntegration() != null && shopOrder.getIntegration() > 0) {
                        // 回退积分并生成积分流水
                        this.refundIntegrationAndCreateHistory(shopOrder.getMemberId(), shopOrder.getIntegration());
                    }
                    if (shopOrder.getGainIntegration() != null
                            && shopOrder.getGainIntegration() > 0
                            && SourceTypeEnum.OFFLINE.getCode().equals(shopOrder.getSourceType())) {
                        // 扣除赠送的积分
                        this.deductPoints(shopOrder.getMemberId(), shopOrder.getGainIntegration());
                        shopOrder.setGainIntegration(0L);
                        shopOrderService.updateById(shopOrder);
                    }
                }
            } else {
                this.accountChangeHandler.orderPartRefundErpAccountChangeHistory(shopOrder, returnApply, isRefundShippingAmount);
                // 佣金解冻相关操作
                this.takeDeliveryHandler.unfreezeDistributorProfit(shopOrder);
                if (shopOrder.getMemberId() != null) {
                    if (shopOrder.getIntegration() != null && shopOrder.getIntegration() > 0) {
                        this.refundIntegrationAndCreateHistory(shopOrder.getMemberId(), returnApply.getIntegration());
                    }
                    if (shopOrder.getGainIntegration() != null
                            && shopOrder.getGainIntegration() > 0
                            && SourceTypeEnum.OFFLINE.getCode().equals(shopOrder.getSourceType())) {
                        // 扣除赠送的积分
                        this.deductPoints(shopOrder.getMemberId(), shopOrder.getGainIntegration());
                        shopOrder.setGainIntegration(0L);
                        shopOrderService.updateById(shopOrder);
                    }
                }
            }
            List<ErpSupplierAccountChangeHistory> erpSupplierAccountChangeHistoryList = erpSupplierAccountChangeHistoryService.list(new LambdaQueryWrapper<ErpSupplierAccountChangeHistory>()
                    .eq(ErpSupplierAccountChangeHistory :: getOriginalNo, shopOrder.getOrderSn())
                    .eq(ErpSupplierAccountChangeHistory :: getOriginalOrderType, OriginalOrderTypeEnum.ORDER.getCode()));
            // 生成退供应商流水
            if (erpSupplierAccountChangeHistoryList != null && erpSupplierAccountChangeHistoryList.size() > 0) {
                this.supplierAccountChangeHandler.generateRefundAccountChangeHistory(shopOrder, returnApply);
            }
        }

        return ajaxResult;
    }



    /**
     * 扣除赠送的积分
     * @param memberId
     * @param gainIntegration
     */
    @DLock(key = "#memberId", use = CacheKeyConstant.MEMBER_UPDATE_POINTS)
    private void deductPoints(Long memberId, Long gainIntegration) {
        ShopMember shopMember = memberService.getById(memberId);
        if (gainIntegration != null) {
            Long currentIntegration = shopMember.getIntegration();
            shopMember.setIntegration(currentIntegration - gainIntegration);

            // 插入积分流水
            ShopIntegrationChangeHistory integrationChangeHistory = new ShopIntegrationChangeHistory();
            integrationChangeHistory.setBeforeIntegration(currentIntegration);
            integrationChangeHistory.setChangeType(IntegrationChangeType.REDUCE.getCode());
            integrationChangeHistory.setChangeCount(gainIntegration);
            integrationChangeHistory.setSourceType(IntegrationSourceType.RETURN_DEDUCTION.getCode());
            integrationChangeHistory.setCreateTime(new Date());
            integrationChangeHistory.setMemberId(memberId);

            this.memberService.updateById(shopMember);
            this.iShopIntegrationChangeHistoryService.save(integrationChangeHistory);
        }
    }

    /**
     * 回退积分并生成积分流水
     *
     * @param memberId
     * @param returnIntegration
     */
    @DLock(key = "#memberId", use = CacheKeyConstant.MEMBER_UPDATE_POINTS)
    public void refundIntegrationAndCreateHistory(Long memberId, Long returnIntegration) {
        ShopMember member = this.memberService.getById(memberId);
        if (returnIntegration != null) {
            Long currentIntegration = member.getIntegration();
            member.setIntegration(currentIntegration + returnIntegration);

            // 插入积分流水
            ShopIntegrationChangeHistory integrationChangeHistory = new ShopIntegrationChangeHistory();
            integrationChangeHistory.setBeforeIntegration(currentIntegration);
            integrationChangeHistory.setChangeType(IntegrationChangeType.ADD.getCode());
            integrationChangeHistory.setChangeCount(returnIntegration);
            integrationChangeHistory.setSourceType(IntegrationSourceType.REFUND.getCode());
            integrationChangeHistory.setCreateTime(new Date());
            integrationChangeHistory.setMemberId(memberId);

            this.memberService.updateById(member);
            this.iShopIntegrationChangeHistoryService.save(integrationChangeHistory);
        }
    }

    public ShopOrderReturnApply updateOrder(ShopOrder shopOrder, String returnApplyId, AjaxResult ajaxResult, Integer orderStatus, LoginUser loginUser) {
        if (!ajaxResult.isSuccess()) {
            return null;
        }
        //如果为全额退款的话才会将订单状态改为已退款，发货单改为已取消，否则状态不变
        if (RefundTypeEnum.RETURN_ALL.getCode().equals(shopOrder.getRefundType())) {
            shopOrder.setStatus(OrderStatusEnum.REFUNDED_MONEY.getCode());
            if (!shopOrder.getWarehouseType().equals(WarehouseTypeEnum.OVERSEAS.getCode())) {
                List<ShopOrderDelivery> shopOrderDeliveryList=shopOrderDeliveryService.getByOrderId(shopOrder.getId());
                if (shopOrderDeliveryList!=null){
                    for (ShopOrderDelivery shopOrderDelivery: shopOrderDeliveryList) {
                        if (shopOrderDelivery.getDeliveryStatus().equals(DeliveryEnums.PAYMENTED.getCode())){
                            shopOrderDelivery.setDeliveryStatus(DeliveryEnums.CANCEL.getCode());
                            shopOrderDeliveryService.updateById(shopOrderDelivery);
                        }
                    }
                }
            }
        } else {
            shopOrder.setStatus(orderStatus);
        }
        Date now = new Date();
        shopOrder.setModifyTime(now);
        shopOrder.setReturnFreightTime(now);
        shopOrder.setIsAfterSaleServiceProcessing(0);

        ShopOrderReturnApply shopOrderReturnApply = this.shopOrderReturnApplyService.getById(returnApplyId);
        shopOrderReturnApply.setStatus(RefundStatusEnum.REFUND_SUCCESS.getCode());
        shopOrderReturnApply.setHandleTime(now);
        shopOrderReturnApply.setHandleMan(loginUser.getUsername());

        shopOrderService.updateById(shopOrder);
        shopOrderReturnApplyService.updateById(shopOrderReturnApply);

        //将活动商品变为普通商品


        if (shopOrder.getWarehouseType().equals(WarehouseTypeEnum.OVERSEAS.getCode())) {
            List<ShopOrderReturnApply> returnApplyList = shopOrderReturnApplyService.list(new LambdaQueryWrapper<ShopOrderReturnApply>()
                    .eq(ShopOrderReturnApply::getOrderId, shopOrder.getId())
                    .eq(ShopOrderReturnApply::getStatus, RefundStatusEnum.REFUND_SUCCESS.getCode()));
            Integer buyCount = shopOrderItemService.getBuyCount(shopOrder.getId());
            Integer takeCount = shopTakeDeliveryItemService.getTakeCount(shopOrder.getId());
            Integer refundCount = 0;
            if (returnApplyList != null && returnApplyList.size() > 0) {
                for (ShopOrderReturnApply returnApply : returnApplyList) {
                    refundCount += shopPortionReturnProductService.getRefundCount(returnApply.getId());
                }
            }
            if (RefundTypeEnum.RETURN_ALL.getCode().equals(shopOrder.getRefundType())
                    && (takeCount == null || takeCount == 0)) {
                shopOrder.setStatus(OrderStatusEnum.REFUNDED_MONEY.getCode());
            } else if (buyCount.equals((takeCount == null ? 0 : takeCount) + refundCount)) {
                shopOrder.setStatus(OrderStatusEnum.SUCCESS.getCode());
                shopOrder.setSignStatus(OrderSignStatusEnum.FINISH.getCode());
                shopOrder.setReceiveTime(new Date());
            }
            shopOrderService.updateById(shopOrder);

        }

        return shopOrderReturnApply;
    }

    private boolean isExistUnCompleteStockIn(String orderSn) {
        boolean result=false;
        LambdaQueryWrapper<ErpStockOut> queryStockOutWrapper = new LambdaQueryWrapper<>();
        //检查是否有出过仓
        queryStockOutWrapper.select(ErpStockOut::getId)
                .eq(ErpStockOut::getDeliveryOutBillNumber, orderSn)
                .in(ErpStockOut::getStatus, StockInStatusEnum.APPROVED.getCode(), StockInStatusEnum.COMPETED.getCode());

        List<ErpStockOut> listOut = erpStockOutService.list(queryStockOutWrapper);

        if (!(listOut == null  || listOut.isEmpty())) {
            //检查是否退货进仓完毕
            LambdaQueryWrapper<ErpStockIn> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.select(ErpStockIn::getId)
                    .eq(ErpStockIn::getStatus, StockInStatusEnum.COMPETED.getCode())
                    .eq(ErpStockIn::getDeliveryInBillNumber, orderSn);

            List<ErpStockIn> list = erpStockInService.list(queryWrapper);
            if (list == null  || list.isEmpty()) {
                result= true;
            }
        }

        return result;
    }
}
