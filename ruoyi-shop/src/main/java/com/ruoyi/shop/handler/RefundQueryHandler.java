package com.ruoyi.shop.handler;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.DLock;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.enums.IsReturnFreightEnum;
import com.ruoyi.erp.common.constant.CacheKeyConstant;
import com.ruoyi.erp.common.enums.DeliveryEnums;
import com.ruoyi.erp.service.IShopTakeDeliveryItemService;
import com.ruoyi.shop.common.enums.*;
import com.ruoyi.shop.domain.*;
import com.ruoyi.shop.service.*;
import com.ruoyi.shop.tools.UePayTools;
import com.ruoyi.shop.tools.UmfDomesticTools;
import com.ruoyi.shop.tools.UmfTools;
import com.ruoyi.shop.tools.UmsTools;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component
public class RefundQueryHandler {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final IShopOrderService shopOrderService;
    private final IShopIntegrationChangeHistoryService iShopIntegrationChangeHistoryService;
    private final IShopMemberService memberService;
    private final UmfTools umfTools;
    private final IShopOrderReturnApplyService shopOrderReturnApplyService;
    private final AccountChangeHandler accountChangeHandler;
    private final IShopOrderDeliveryService shopOrderDeliveryService;
//    private final ELPayTools elPayTools;
    private final IShopOrderItemService shopOrderItemService;
    private final IShopTakeDeliveryItemService shopTakeDeliveryItemService;
    private final IShopPortionReturnProductService shopPortionReturnProductService;
    private final SupplierAccountChangeHandler supplierAccountChangeHandler;
    private final TakeDeliveryHandler takeDeliveryHandler;
    private final UmfDomesticTools umfDomesticTools;
    private final UePayTools uePayTools;
    private final UmsTools umsTools;

    public synchronized AjaxResult handler(String orderId, LoginUser loginUser) {
        AjaxResult ajaxResult = AjaxResult.success();
        ShopOrderReturnApply returnApply = shopOrderReturnApplyService.getByOrderId(Long.parseLong(orderId));
        // 判断订单状态
        ShopOrder shopOrder = this.shopOrderService.getById(orderId);
        Integer orderStatus = shopOrder.getStatus();

        // 调用渠道退款
        if (!shopOrder.getSourceType().equals(SourceTypeEnum.OFFLINE.getCode())) {
            if (PayTypeEnum.UMF_DESK.getCode().equals(shopOrder.getPayType()) ||
                    PayTypeEnum.UMF_BANK_CARD.getCode().equals(shopOrder.getPayType()) ||
                    PayTypeEnum.UMF_WX_PUBLIC.getCode().equals(shopOrder.getPayType())) {
                ajaxResult = umfTools.umfQueryRefund(shopOrder);
            } else if (PayTypeEnum.UMF_DOMESTIC_WX_PUBLIC.getCode().equals(shopOrder.getPayType())) {
                ajaxResult =umfDomesticTools.queryRefund(shopOrder);
            }else if(PayTypeEnum.UEPAY.getCode().equals(shopOrder.getPayType())){
                ajaxResult = uePayTools.queryRefund(shopOrder);
            }else if(PayTypeEnum.UMS_DH_WX_PAY.getCode().equals(shopOrder.getPayType()) || PayTypeEnum.UMS_DH_BANK_PAY.getCode().equals(shopOrder.getPayType())){
                ajaxResult = umsTools.queryRefund(shopOrder);
            }else {
                return AjaxResult.error(Constants.ERROR_MESSAGE_CODE,"类型错误");
            }
        }else {
            return AjaxResult.error(Constants.ERROR_MESSAGE_CODE,"类型错误");
        }

        // 更新订单相关信息
        returnApply = this.updateOrder(shopOrder, returnApply.getId(), ajaxResult, orderStatus, loginUser);


        if (returnApply != null) {
            // 生成退款流水
            if (shopOrder.getRefundType() == RefundTypeEnum.RETURN_ALL.getCode().intValue()) {
                this.accountChangeHandler.orderRefundErpAccountChangeHistory(shopOrder, IsReturnFreightEnum.TRUE.getCode().equals(shopOrder.getIsReturnFreight()));
                if (shopOrder.getIntegration() != null && shopOrder.getIntegration() > 0 && shopOrder.getMemberId() != null) {
                    // 回退积分并生成积分流水
                    this.refundIntegrationAndCreateHistory(shopOrder.getMemberId(), shopOrder.getIntegration());
                }
            } else {
                this.accountChangeHandler.orderPartRefundErpAccountChangeHistory(shopOrder, returnApply, IsReturnFreightEnum.TRUE.getCode().equals(shopOrder.getIsReturnFreight()));
                // 佣金解冻相关操作
                this.takeDeliveryHandler.unfreezeDistributorProfit(shopOrder);
                if (shopOrder.getIntegration() != null && shopOrder.getIntegration() > 0 && shopOrder.getMemberId() != null) {
                    this.refundIntegrationAndCreateHistory(shopOrder.getMemberId(), returnApply.getIntegration());
                }
            }
            // 生成退供应商流水
            this.supplierAccountChangeHandler.generateRefundAccountChangeHistory(shopOrder, returnApply);
        }

        return ajaxResult;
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

    public ShopOrderReturnApply updateOrder(ShopOrder shopOrder, Long returnApplyId, AjaxResult ajaxResult, Integer orderStatus, LoginUser loginUser) {
        if (!ajaxResult.isSuccess()) {
            return null;
        }
        //如果为全额退款的话才会将订单状态改为已退款，发货单改为已取消，否则状态不变
        if (RefundTypeEnum.RETURN_ALL.getCode().equals(shopOrder.getRefundType())) {
            shopOrder.setStatus(OrderStatusEnum.REFUNDED_MONEY.getCode());
            if (!shopOrder.getWarehouseType().equals(WarehouseTypeEnum.OVERSEAS.getCode())) {
                ShopOrderDelivery shopOrderDelivery = shopOrderDeliveryService.getOne(new LambdaQueryWrapper<ShopOrderDelivery>()
                        .eq(ShopOrderDelivery :: getOrderId, shopOrder.getId())
                        .eq(ShopOrderDelivery :: getDeliveryStatus, DeliveryEnums.PAYMENTED.getCode()));
                if(shopOrderDelivery != null) {
                    shopOrderDelivery.setDeliveryStatus(DeliveryEnums.CANCEL.getCode());
                    shopOrderDeliveryService.updateById(shopOrderDelivery);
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
                shopOrderService.updateById(shopOrder);
            } else if (buyCount.equals((takeCount == null ? 0 : takeCount) + refundCount)) {
                shopOrder.setStatus(OrderStatusEnum.RECEIVED.getCode());
                shopOrder.setSignStatus(OrderSignStatusEnum.FINISH.getCode());
                shopOrder.setReceiveTime(new Date());
                shopOrderService.updateById(shopOrder);
            }
        }

        return shopOrderReturnApply;
    }
}
