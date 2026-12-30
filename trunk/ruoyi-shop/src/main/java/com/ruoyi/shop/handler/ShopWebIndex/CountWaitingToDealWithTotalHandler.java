package com.ruoyi.shop.handler.ShopWebIndex;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.erp.common.enums.InventoryOutStatusEnum;
import com.ruoyi.erp.common.enums.TakeDeliveryStatusEnums;
import com.ruoyi.model.domain.ErpTakeDeliveryRecord;
import com.ruoyi.erp.service.IErpStockInService;
import com.ruoyi.erp.service.IShopTakeDeliveryRecordService;
import com.ruoyi.shop.common.enums.OrderStatusEnum;
import com.ruoyi.shop.common.enums.RefundStatusEnum;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.shop.domain.ShopOrderReturnApply;
import com.ruoyi.shop.model.WebIndexModel;
import com.ruoyi.shop.service.IShopOrderReturnApplyService;
import com.ruoyi.shop.service.IShopOrderService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

/**
 * 统计：待处理事务
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component
public class CountWaitingToDealWithTotalHandler {

    private final static Logger LOGGER = LoggerFactory.getLogger(CountWaitingToDealWithTotalHandler.class);
    private final IShopOrderService orderService;
    @Qualifier("shopOrderRefundApplyService")
    private final IShopOrderReturnApplyService shopOrderRefundApplyService;
    private final IShopTakeDeliveryRecordService iShopTakeDeliveryRecordService;
    private final IErpStockInService erpStockInService;

    public WebIndexModel run(WebIndexModel webIndexModel) {

        LambdaQueryWrapper<ShopOrder> lqw = new LambdaQueryWrapper<>();
        // 待付款订单
        lqw.eq(ShopOrder::getDeleteStatus, 0);
        lqw.eq(ShopOrder::getStatus, OrderStatusEnum.PENDING_PAYMENT.getCode());
        Integer waitPayOrder = orderService.count(lqw);
        webIndexModel.setWaitPayOrder(waitPayOrder);

        // 已完成订单
        lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopOrder::getDeleteStatus, 0);
        lqw.eq(ShopOrder::getStatus, OrderStatusEnum.SUCCESS.getCode());
        Integer finalOrder = orderService.count(lqw);
        webIndexModel.setFinalOrder(finalOrder);

        // 待确认收货订单：系统累计，状态为已发货的订单的总数
        lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopOrder::getDeleteStatus, 0);
        lqw.eq(ShopOrder::getStatus, OrderStatusEnum.SHIPPED.getCode());
        Integer waitConfirmedReceive = orderService.count(lqw);
        webIndexModel.setWaitConfirmedReceive(waitConfirmedReceive);

        // 待发货订单：系统累计，状态为待发货的订单的总数
        lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopOrder::getDeleteStatus, 0);
        lqw.eq(ShopOrder::getStatus, OrderStatusEnum.PAYMENTED.getCode());
        Integer waitConfirmedDeliver = orderService.count(lqw);
        webIndexModel.setWaitConfirmedDeliver(waitConfirmedDeliver);

        // 待处理银行汇款订单：系统累计，状态为代付款，尚未上传到账凭证的订单总数
        lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopOrder::getDeleteStatus, 0);
        lqw.eq(ShopOrder::getStatus, OrderStatusEnum.PENDING_PAYMENT.getCode());
        lqw.eq(ShopOrder::getPayType,3);
        lqw.isNotNull(ShopOrder::getRemittanceCertificate);
        webIndexModel.setWaitingProcessingOrderTotal(orderService.count(lqw));

        // 待处理退款申请：系统累计，状态为等待审核，审核通过，商品寄回，待退款的退款单
        LambdaQueryWrapper<ShopOrderReturnApply> orderReturnLqw = new LambdaQueryWrapper<>();
        orderReturnLqw.in(ShopOrderReturnApply::getStatus, new Integer[]{
                RefundStatusEnum.REVIEW.getCode(),
                RefundStatusEnum.REVIEW_PASS.getCode(),
                RefundStatusEnum.PRODUCT_RETURN.getCode(),
                RefundStatusEnum.PENDING_REFUND.getCode()
        });
        webIndexModel.setWaitHandleRefundApply(shopOrderRefundApplyService.count(orderReturnLqw));

        // 新缺货登记

        // 待处理退货订单

        // 广告位计量到期

        //待处理提货出仓
        ErpTakeDeliveryRecord shopTakeDeliveryRecord = new ErpTakeDeliveryRecord();
        //待取货
        shopTakeDeliveryRecord.setStatus(TakeDeliveryStatusEnums.TO_WRITTEN_OFF.getCode());
        List<ErpTakeDeliveryRecord> shopTakeDeliveryRecords = iShopTakeDeliveryRecordService.getRecordsList(shopTakeDeliveryRecord);
        Integer outOfWarehouse = shopTakeDeliveryRecords.size();
        webIndexModel.setOutOfWarehouse(outOfWarehouse);


        //待处理提货退仓
        /*ShopTakeDeliveryRecord record = new ShopTakeDeliveryRecord();
        record.setStatus(TakeDeliveryStatusEnums.CANCELLED.getCode());
        record.setStockOutStatus(1);
        List<ShopTakeDeliveryRecord> takeDeliveryRecords = iShopTakeDeliveryRecordService.getRecordsList(record);*/
        /*LambdaQueryWrapper<ErpStockIn> wrapper = new LambdaQueryWrapper<ErpStockIn>()
                .in(ErpStockIn::getInType, StockInTypeEnum.SELF_WITHDRAWAL.getCode(),StockInTypeEnum.OFFLINE_SALES_REFUND.getCode())
                .in(ErpStockIn::getStatus, Arrays.asList(StockInStatusEnum.CAREATED.getCode(),
                        StockInStatusEnum.APPROVED.getCode()));
        webIndexModel.setReturnOfWarehouse(erpStockInService.count(wrapper));*/
        LambdaQueryWrapper<ErpTakeDeliveryRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ErpTakeDeliveryRecord::getStatus, TakeDeliveryStatusEnums.CANCELLED.getCode())
                .in(ErpTakeDeliveryRecord::getStockOutStatus, Arrays.asList(InventoryOutStatusEnum.OUTING_OF_STOCK.getCode(), InventoryOutStatusEnum.OUT_OF_STOCK.getCode()));
        webIndexModel.setReturnOfWarehouse( iShopTakeDeliveryRecordService.count(wrapper));


        return webIndexModel;

    }

}
