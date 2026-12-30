package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.erp.common.enums.DeliveryEnums;
import com.ruoyi.erp.common.enums.WarehouseProductTypeEnum;
import com.ruoyi.erp.common.enums.WarehouseProductsStatusEnum;
import com.ruoyi.erp.service.IErpAccountChangeHistoryService;
import com.ruoyi.erp.service.IErpStockOutService;
import com.ruoyi.erp.service.IErpWarehouseProductsService;
import com.ruoyi.model.domain.ErpWarehouseProducts;
import com.ruoyi.shop.common.enums.*;
import com.ruoyi.shop.domain.*;
import com.ruoyi.shop.handler.RefundInventoryHandler;
import com.ruoyi.shop.handler.TakeDeliveryRefundHandle;
import com.ruoyi.shop.mapper.ShopOrderReturnApplyMapper;
import com.ruoyi.shop.model.UpdateOrderStatusModel;
import com.ruoyi.shop.service.*;
import com.ruoyi.shop.tools.TakeDeliveryTools;
import com.ruoyi.shop.utils.CommonUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * 订单退货申请Service业务层处理
 *
 * @author ruoyi
 * @date 2021-03-09
 */
@Service("shopOrderReturnApplyService")
public class ShopOrderReturnApplyServiceImpl extends ServiceImpl<ShopOrderReturnApplyMapper, ShopOrderReturnApply> implements IShopOrderReturnApplyService {
    @Autowired
    private IShopOrderDeliveryItemService shopOrderDeliveryItemService;
    @Autowired
    private IShopOrderService shopOrderService;
    @Autowired
    private IShopOrderItemService shopOrderItemService;
    @Autowired
    private RefundInventoryHandler refundInventoryHandler;
    @Autowired
    private TakeDeliveryTools takeDeliveryTools;
    @Autowired
    private IShopOrderWarehouseProductsService shopOrderWarehouseProductsService;
    @Autowired
    private IShopPortionReturnProductService shopPortionReturnProductService;
    @Autowired
    private IShopPortionReturnProductRfidService shopPortionReturnProductRfidService;
    @Autowired
    private IErpWarehouseProductsService erpWarehouseProductsService;
    @Autowired
    private IErpAccountChangeHistoryService erpAccountChangeHistoryService;
    @Autowired
    private IShopProductService shopProductService;
    @Autowired
    private IShopMemberService shopMemberService;

    @Autowired
    private IErpStockOutService erpStockOutService;

    @Autowired
    private IShopOrderDeliveryService shopOrderDeliveryService;

//    @Autowired
//    private IShopTakeDeliveryRecordService shopTakeDeliveryRecordService;

    //    @Autowired
//    private IShopTakeDeliveryItemService shopTakeDeliveryItemService;
    @Autowired
    private TakeDeliveryRefundHandle takeDeliveryRefundHandle;

    @Override
    @Transactional
    public int updateStatus(Long id, UpdateOrderStatusModel statusParam) {
        Integer status = statusParam.getStatus();
        ShopOrderReturnApply returnApply = this.getById(id);
        ShopOrder order = shopOrderService.getById(returnApply.getOrderId());
        // 国内退货
        if (WarehouseTypeEnum.DOMESTIC.getCode().equals(order.getWarehouseType())) {
            if (status.equals(1)) {
                //审核通过
                returnApply.setId(id);
                returnApply.setStatus(RefundStatusEnum.REVIEW_PASS.getCode());
                returnApply.setHandleTime(new Date());
                returnApply.setHandleMan(statusParam.getHandleMan());
                returnApply.setHandleNote(statusParam.getHandleNote());
                //将待发货的商品更新状态
                List<ShopOrderItem> shopOrderItemList = shopOrderItemService.list(new LambdaQueryWrapper<ShopOrderItem>().eq(ShopOrderItem::getOrderId, order.getId()));
                List<ShopOrderDeliveryItemSendMailDomain> deliveryItemList = shopOrderDeliveryItemService.getOrderItemByOrderId(order.getId());
                if (order.getStatus().equals(OrderStatusEnum.PAYMENTED.getCode())) {
                    refundInventoryHandler.handle(shopOrderItemList, returnApply);
                }
                //国内退货审批通过，记录订单商品的退回数量 ,全退
                for (ShopOrderItem orderItem : shopOrderItemList) {
                    shopOrderItemService.updateProductReturnQty(orderItem.getId(), orderItem.getProductQuantity().intValue());
                }

                boolean isOut = false;//检查 是否有出过仓
                if (SourceTypeEnum.OFFLINE.getCode().equals(order.getSourceType())) {
                    isOut = true;
                } else {
                    Long deliveryID;
//                    List<ShopOrderDeliveryItemSendMailDomain> deliveryItemList = shopOrderDeliveryItemService.getOrderItemByOrderId(order.getId());
                    for (ShopOrderDeliveryItemSendMailDomain deliveryItem : deliveryItemList) {
                        if (deliveryItem.getOutQty() > 0) {
                            isOut = true;
                            break;
                        }
                    }
                    if (!SourceTypeEnum.OFFLINE.getCode().equals(order.getSourceType())) {
                        ShopOrderDelivery shopOrderDeliveries = shopOrderDeliveryService.getByOrderId(order.getId()).get(0);
                        shopOrderDeliveries.setDeliveryStatus(DeliveryEnums.CANCEL.getCode());
                        shopOrderDeliveryService.updateById(shopOrderDeliveries);
                        deliveryID = shopOrderDeliveryService.getByOrderIdForInt(order.getId());
                        if (deliveryID != null) {
                            erpStockOutService.cancelStockOutByOrderId(deliveryID);
                        }
                    }
                }


                //TODO
                if (isOut) {
                    returnApply.setStatus(RefundStatusEnum.PRODUCT_RETURN.getCode());
                } else {
                    returnApply.setStatus(RefundStatusEnum.PENDING_REFUND.getCode());
                }


                //如果国内仓退款的话，将订单的rfid存进退款商品的rfid表中
                if (SourceTypeEnum.OFFLINE.getCode().equals(order.getSourceType())) {
                    this.saveReturnProductRfid(returnApply, order);
                }

                // 更新退货的RFID状态
                this.updateRfidStatus(returnApply, order);

                // 将流水设为 不需要解冻，避免定时任务将其解冻
                this.erpAccountChangeHistoryService.updateNotNeedUnfreeze(order.getOrderSn());
            } else if (status.equals(2)) {
                //商品寄回
                returnApply.setId(id);
                returnApply.setStatus(RefundStatusEnum.PRODUCT_RETURN.getCode());
                returnApply.setReceiveTime(new Date());
                returnApply.setReceiveMan(statusParam.getReceiveMan());
                returnApply.setReceiveNote(statusParam.getReceiveNote());
            } else if (status.equals(3)) {
                //审核拒绝
                returnApply.setId(id);
                returnApply.setStatus(RefundStatusEnum.REVIEW_REJECT.getCode());
                returnApply.setHandleTime(new Date());
                returnApply.setHandleMan(statusParam.getHandleMan());
                returnApply.setHandleNote(statusParam.getHandleNote());
                int updateResult = baseMapper.updateById(returnApply);

                order.setIsAfterSaleServiceProcessing(0);
                this.shopOrderService.updateById(order);
                if (this.takeDeliveryTools.isNeedResetRefundType(order.getId())) {
                    this.shopOrderService.resetRefundType(order); // 将 refundType 设为 null
                }

                return updateResult;
            } else if (status.equals(4)) {
                //退款失败
                returnApply.setId(id);
                returnApply.setStatus(RefundStatusEnum.REFUND_FAIL.getCode());
                returnApply.setHandleTime(new Date());
                returnApply.setHandleMan(statusParam.getHandleMan());
                returnApply.setHandleNote(statusParam.getHandleNote());
            } else if (status.equals(5)) {
                //退款成功
                returnApply.setId(id);
                returnApply.setStatus(RefundStatusEnum.REFUND_SUCCESS.getCode());
                returnApply.setHandleTime(new Date());
                returnApply.setHandleMan(statusParam.getHandleMan());
                returnApply.setHandleNote(statusParam.getHandleNote());
            } else {
                if (!status.equals(6)) {
                    return 0;
                }
            }
//        rebates(id,status,returnApply);
            return baseMapper.updateById(returnApply);
        } else {
            return this.updateStatusOverseas(id, statusParam);
        }

    }

    private void updateRfidStatus(ShopOrderReturnApply returnApply, ShopOrder order) {
        List<ErpWarehouseProducts> warehouseProductsList = this.erpWarehouseProductsService.getListByOrderReturnApplyId(returnApply.getId());
        if (warehouseProductsList != null && warehouseProductsList.size() > 0) {
            for (ErpWarehouseProducts o : warehouseProductsList) {
                ShopProduct product = this.shopProductService.getById(o.getProductId());
                if (o.getWarehouseProductType() == WarehouseProductTypeEnum.COMMON.getCode().intValue()) {
                    if (product.getProductType() == ProductType.SINGPRODUCT.getCode().intValue()) { // 单品
                        if (WarehouseTypeEnum.OVERSEAS.getCode().equals(order.getWarehouseType())) { // 海外仓自提退仓
                            o.setStatus(WarehouseProductsStatusEnum.TO_OUT.getCode());
                        } else if (WarehouseTypeEnum.DOMESTIC.getCode().equals(order.getWarehouseType())) { // 国内仓退货进仓
                            o.setStatus(WarehouseProductsStatusEnum.TO_SALE.getCode());
                        }
                    } else { // 套装
                        if (WarehouseTypeEnum.OVERSEAS.getCode().equals(order.getWarehouseType())) {
                            o.setStatus(WarehouseProductsStatusEnum.TO_OUT.getCode());
                        } else if (WarehouseTypeEnum.DOMESTIC.getCode().equals(order.getWarehouseType())) {
                            o.setStatus(WarehouseProductsStatusEnum.TO_SALE.getCode());
                        }
                    }
                } else if (o.getWarehouseProductType() == WarehouseProductTypeEnum.ACTIVITY.getCode().intValue()
                        || o.getWarehouseProductType() == WarehouseProductTypeEnum.SECKILL.getCode().intValue()) {
                    if (product.getProductType() == ProductType.SINGPRODUCT.getCode().intValue()) {
                        if (WarehouseTypeEnum.OVERSEAS.getCode().equals(order.getWarehouseType())) { // 海外仓自提退仓
                            o.setStatus(WarehouseProductsStatusEnum.LOCKED.getCode());
                        } else if (WarehouseTypeEnum.DOMESTIC.getCode().equals(order.getWarehouseType())) { // 国内仓退货进仓
                            o.setStatus(WarehouseProductsStatusEnum.TO_SALE.getCode());
                            o.setWarehouseProductType(WarehouseProductTypeEnum.COMMON.getCode());

                        }
                    } else {
                        if (WarehouseTypeEnum.OVERSEAS.getCode().equals(order.getWarehouseType())) {
                            o.setStatus(WarehouseProductsStatusEnum.LOCKED.getCode());
                        } else if (WarehouseTypeEnum.DOMESTIC.getCode().equals(order.getWarehouseType())) {
                            o.setStatus(WarehouseProductsStatusEnum.LOCKED.getCode());
                        }
                    }
                }
            }
        }
    }

    public void saveReturnProductRfid(ShopOrderReturnApply shopOrderReturnApply, ShopOrder shopOrder) {
        List<ShopPortionReturnProduct> shopPortionReturnProductList = shopPortionReturnProductService.getPortionReturnProductListByApplyId(shopOrderReturnApply.getId());
        List<Long> ids = new ArrayList<>();
        ShopPortionReturnProductRfid shopPortionReturnProductRfid;
        List<ShopPortionReturnProductRfid> shopPortionReturnProductRfidList = new ArrayList<>();
        for (ShopPortionReturnProduct shopPortionReturnProduct : shopPortionReturnProductList) {
            //取出跟订单商品所有的rfid商品
            List<ShopOrderWarehouseProducts> shopOrderWarehouseProductsList = shopOrderWarehouseProductsService.getListAndRfidByOrderItemId(shopPortionReturnProduct.getShopItemId());
            for (ShopOrderWarehouseProducts shopOrderWarehouseProducts : shopOrderWarehouseProductsList) {
                shopPortionReturnProductRfid = new ShopPortionReturnProductRfid();
                shopPortionReturnProductRfid.setPortionReturnProductId(shopPortionReturnProduct.getId());
                shopPortionReturnProductRfid.setRfid(shopOrderWarehouseProducts.getRfid());
                shopPortionReturnProductRfidList.add(shopPortionReturnProductRfid);
            }
            ids.add(shopPortionReturnProduct.getShopItemId());
        }
        shopPortionReturnProductRfidService.saveBatch(shopPortionReturnProductRfidList);
        //减销量
        if (!(shopOrder.getStatus().equals(OrderStatusEnum.PAYMENTED.getCode())) || shopOrder.getStatus().equals(OrderStatusEnum.PENDING_PAYMENT.getCode())) {
            List<ShopOrderItem> shopOrderItemList = shopOrderItemService.list(new LambdaQueryWrapper<ShopOrderItem>().in(ShopOrderItem::getId, ids));
            for (ShopOrderItem shopOrderItem : shopOrderItemList) {
                refundInventoryHandler.productSalesVolumeUp(shopOrderItem);
            }
        }
    }

    @Override
    public ShopOrderReturnApply getOrderReturnApplyDetailsData(Long id) {
        return baseMapper.getOrderReturnApplyDetailsData(id);
    }

    @Override
    public Integer countOrderReturnApplyByMemberId(Long memberId) {
        LambdaQueryWrapper<ShopOrderReturnApply> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopOrderReturnApply::getMemberId, memberId);
        lqw.in(ShopOrderReturnApply::getStatus, Arrays.asList(
                RefundStatusEnum.REVIEW.getCode(),
                RefundStatusEnum.REVIEW_PASS.getCode(),
                RefundStatusEnum.PRODUCT_RETURN.getCode(),
                RefundStatusEnum.PENDING_REFUND.getCode()
        ));
        return super.count(lqw);
    }

    @Override
    public ShopOrderReturnApply getByOrderId(Long orderId) {
        return this.getOne(new LambdaQueryWrapper<ShopOrderReturnApply>().eq(ShopOrderReturnApply::getOrderId, orderId).ne(ShopOrderReturnApply::getStatus, RefundStatusEnum.REVIEW_REJECT.getCode()));
    }

    @Override
    public TableDataInfo getOrderReturnApplyTableDataInfo(Integer showRefundStatus, Long id, Integer pageSize, Integer currentPage) {
        if (pageSize != null && currentPage != null) {
            PageHelper.startPage(currentPage, pageSize);
        }

        LambdaQueryWrapper<ShopOrderReturnApply> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopOrderReturnApply::getMemberId, id);

        if (ShowRefundStatusEnum.WAITING_APPROVE.getCode() == showRefundStatus) {

            // 待审批 --> 审核中
            lqw.eq(ShopOrderReturnApply::getStatus, RefundStatusEnum.REVIEW.getCode());

        } else if (ShowRefundStatusEnum.WAITING_PUT_IN_STORAGE.getCode() == showRefundStatus) {

            // 待入库 --> 审核通过、商品寄回
            lqw.in(ShopOrderReturnApply::getStatus, Arrays.asList(
                    RefundStatusEnum.PRODUCT_RETURN.getCode(),
                    RefundStatusEnum.REVIEW_PASS.getCode()
            ));

        } else if (ShowRefundStatusEnum.WAITING_REFUND.getCode() == showRefundStatus) {

            // 待退款 --> 待退款
            lqw.eq(ShopOrderReturnApply::getStatus, RefundStatusEnum.PENDING_REFUND.getCode());

        } else if (ShowRefundStatusEnum.FINISHED.getCode() == showRefundStatus) {
            // 已完成 --> 审核拒绝、退款成功、退款失败
            lqw.in(ShopOrderReturnApply::getStatus, Arrays.asList(
                    RefundStatusEnum.REVIEW_REJECT.getCode(),
                    RefundStatusEnum.REFUND_FAIL.getCode(),
                    RefundStatusEnum.REFUND_SUCCESS.getCode()
            ));
        }
        lqw.orderByDesc(ShopOrderReturnApply::getCreateTime);

        List<ShopOrderReturnApply> list = super.list(lqw);

        TableDataInfo rspData = new TableDataInfo();
        rspData.setRows(list);
        rspData.setTotal(new PageInfo<>(list).getTotal());
        return rspData;
    }

    @Override
    public List<ShopOrderReturnApply> getList(ShopOrderReturnApply shopOrderReturnApply) {
        if (shopOrderReturnApply.getApplyBeginTime() != null) {
            shopOrderReturnApply.setApplyBeginTime(DateUtils.truncate(shopOrderReturnApply.getApplyBeginTime(), Calendar.DATE));
        }
        if (shopOrderReturnApply.getApplyEndTime() != null) {
            shopOrderReturnApply.setApplyEndTime(DateUtils.ceiling(shopOrderReturnApply.getApplyEndTime(), Calendar.DATE));
        }
        if (shopOrderReturnApply.getHandleBeginTime() != null) {
            shopOrderReturnApply.setHandleBeginTime(DateUtils.truncate(shopOrderReturnApply.getHandleBeginTime(), Calendar.DATE));
        }
        if (shopOrderReturnApply.getHandleEndTime() != null) {
            shopOrderReturnApply.setHandleEndTime(DateUtils.ceiling(shopOrderReturnApply.getHandleEndTime(), Calendar.DATE));
        }
        return baseMapper.getList(shopOrderReturnApply);
    }

    @Override
    public void saveOfflineSalesRefund(Long orderId) {
        ShopOrder shopOrder = shopOrderService.getById(orderId);
        if (shopOrder == null) {
            throw new RuntimeException("该订单不存在");
        }
        if(shopOrder.getIsAfterSaleServiceProcessing() == 1){
            throw new RuntimeException("订单已在售后处理中，请勿重复创建");
        }
        List<ShopOrderItem> shopOrderItemList = shopOrderItemService.list(new LambdaQueryWrapper<ShopOrderItem>()
                .eq(ShopOrderItem::getOrderId, shopOrder.getId()));
        Map<String, BigDecimal> map = getAmount(shopOrder.getId(), getReturnItemArr(shopOrderItemList));
        ShopMember member = shopMemberService.getById(shopOrder.getMemberId());
        ShopOrderReturnApply shopOrderReturnApply = new ShopOrderReturnApply();
        shopOrderReturnApply.setOrderId(shopOrder.getId());
        shopOrderReturnApply.setOrderSn(shopOrder.getOrderSn());
        shopOrderReturnApply.setMemberId(shopOrder.getMemberId());
        if (member != null) {
            shopOrderReturnApply.setReturnName(member.getUsername());
            shopOrderReturnApply.setReturnPhone(member.getPhone());
        }
        shopOrderReturnApply.setReason("其它问题");
        shopOrderReturnApply.setCreateTime(new Date());
        shopOrderReturnApply.setReturnAmount(map.get("refundAmount"));
        shopOrderReturnApply.setWarehouseId(shopOrder.getWarehouseId());
        shopOrderReturnApply.setRefundDiscountAmount(map.get("refundDiscountAmount"));
        shopOrderReturnApply.setRefundPercent(map.get("refundPercent"));
        shopOrderReturnApply.setReturnSaleAmount(map.get("refundProductPriceSum"));
        shopOrderReturnApply.setIntegration(map.get("integration").longValue());
        super.save(shopOrderReturnApply);
        BigDecimal refundUnitCost = BigDecimal.ZERO;
        for (ShopOrderItem shopOrderItem : shopOrderItemList) {
            ShopPortionReturnProduct shopPortionReturnProduct = new ShopPortionReturnProduct();
            shopPortionReturnProduct.setOrderId(shopOrder.getId());
            shopPortionReturnProduct.setReturnApplyId(shopOrderReturnApply.getId());
            shopPortionReturnProduct.setProductId(shopOrderItem.getProductId());
            shopPortionReturnProduct.setProductPic(shopOrderItem.getProductPic());
            shopPortionReturnProduct.setProductName(shopOrderItem.getProductName());
            shopPortionReturnProduct.setProductAttr(shopOrderItem.getProductAttr());
            shopPortionReturnProduct.setProductCount(shopOrderItem.getProductQuantity());
            shopPortionReturnProduct.setProductBrand(shopOrderItem.getProductBrand());
            shopPortionReturnProduct.setProductPrice(shopOrderItem.getProductPrice());
            shopPortionReturnProduct.setCreateTime(new Date());
            shopPortionReturnProduct.setShopItemId(shopOrderItem.getId());
            shopPortionReturnProduct.setCouponAmount(this.calculateRefundCouponAmount(shopPortionReturnProduct, shopOrderItem));
            shopPortionReturnProductService.save(shopPortionReturnProduct);
            refundUnitCost = refundUnitCost.add(shopOrderItem.getUnitCost().multiply(new BigDecimal(shopOrderItem.getProductQuantity()))).setScale(2, RoundingMode.HALF_UP);
        }
        shopOrderReturnApply.setRefundUnitCost(refundUnitCost);
        shopOrder.setRefundType(RefundTypeEnum.RETURN_ALL.getCode());
        shopOrder.setIsAfterSaleServiceProcessing(1);
        shopOrderService.updateById(shopOrder);

        shopOrderReturnApply.setStatus(RefundStatusEnum.REVIEW.getCode());
        super.updateById(shopOrderReturnApply);
    }

    private int updateStatusOverseas(Long id, UpdateOrderStatusModel statusParam) {
        int status = statusParam.getStatus();
        int result;
        ShopOrderReturnApply returnApply = this.getById(id);
        ShopOrder order;
        RefundStatusEnum refundStatusEnum = RefundStatusEnum.getByValue(status);
        switch (refundStatusEnum) {
            case REVIEW_PASS: //退货审批通过
                order = shopOrderService.getById(returnApply.getOrderId());
                returnApply.setStatus(RefundStatusEnum.REVIEW_PASS.getCode());
                returnApply.setHandleTime(new Date());
                returnApply.setHandleMan(statusParam.getHandleMan());
                returnApply.setHandleNote(statusParam.getHandleNote());


                //境外退货审批通时，增加订单商品的退货数
                List<ShopOrderItem> shopOrderItemList = shopOrderItemService.list(new LambdaQueryWrapper<ShopOrderItem>().eq(ShopOrderItem::getOrderId, order.getId()));

                List<ShopPortionReturnProduct> shopPortionReturnProductList = shopPortionReturnProductService.getPortionReturnProductListByApplyId(returnApply.getId());
                for (ShopPortionReturnProduct returnProduct : shopPortionReturnProductList) {
                    for (ShopOrderItem orderItem : shopOrderItemList) {
                        orderItem.setProductReturnQty(orderItem.getProductReturnQty() != null ? orderItem.getProductReturnQty() : 0);
                        if (returnProduct.getShopItemId().equals(orderItem.getId())) {
                            shopOrderItemService.updateProductReturnQty(orderItem.getId(), orderItem.getProductReturnQty() + returnProduct.getProductCount().intValue());
                        }
                    }
                }


                if (SourceTypeEnum.OFFLINE.getCode().equals(order.getSourceType())) {
                    returnApply.setStatus(RefundStatusEnum.PRODUCT_RETURN.getCode());
                    //将订单的rfid存进退款商品的rfid表中
                    this.saveReturnProductRfid(returnApply, order);
                    // 更新退货的RFID状态
                    this.updateRfidStatus(returnApply, order);
                } else {
                    //将待发货的商品更新状态
                    if (order.getStatus().equals(OrderStatusEnum.PAYMENTED.getCode())) {

                        takeDeliveryRefundHandle.handle(shopOrderItemList, returnApply);
                        //  refundInventoryHandler.handle(shopOrderItemList, returnApply);
                    }
                    //检查 是否有出过仓
//                    List<ErpTakeDeliveryRecord> erpTakeDeliveryRecordList = shopTakeDeliveryRecordService.getByOrderId(order.getId());
                    int stockOutStatus = 0;
//                    for (ErpTakeDeliveryRecord erpTakeDeliveryRecord : erpTakeDeliveryRecordList) {
//                       if(takeDeliveryTools.cancelTakeDelivery(erpTakeDeliveryRecord)==1){
//                           stockOutStatus=1;
//                       } for test
//                    }
                    if (stockOutStatus == 1) {
                        returnApply.setStatus(RefundStatusEnum.PRODUCT_RETURN.getCode());
                    } else {
                        returnApply.setStatus(RefundStatusEnum.PENDING_REFUND.getCode());
                    }

                    // 更新退货的RFID状态
                    this.updateRfidStatus(returnApply, order);
                }
                // 将流水设为 不需要解冻，避免定时任务将其解冻
                this.erpAccountChangeHistoryService.updateNotNeedUnfreeze(order.getOrderSn());
                break;
            case PRODUCT_RETURN:
                //商品寄回
                returnApply.setStatus(RefundStatusEnum.PRODUCT_RETURN.getCode());
                returnApply.setReceiveTime(new Date());
                returnApply.setReceiveMan(statusParam.getReceiveMan());
                returnApply.setReceiveNote(statusParam.getReceiveNote());
            case REVIEW_REJECT:
                //审核拒绝
                returnApply.setStatus(RefundStatusEnum.REVIEW_REJECT.getCode());
                returnApply.setHandleTime(new Date());
                returnApply.setHandleMan(statusParam.getHandleMan());
                returnApply.setHandleNote(statusParam.getHandleNote());
                order = shopOrderService.getById(returnApply.getOrderId());
                order.setIsAfterSaleServiceProcessing(0);
                this.shopOrderService.updateById(order);
                if (this.takeDeliveryTools.isNeedResetRefundType(order.getId())) {
                    this.shopOrderService.resetRefundType(order); // 将 refundType 设为 null
                }

            case REFUND_FAIL:
                //退款失败
                returnApply.setStatus(RefundStatusEnum.REFUND_FAIL.getCode());
                returnApply.setHandleTime(new Date());
                returnApply.setHandleMan(statusParam.getHandleMan());
                returnApply.setHandleNote(statusParam.getHandleNote());

            case REFUND_SUCCESS:
                //退款成功
                returnApply.setStatus(RefundStatusEnum.REFUND_SUCCESS.getCode());
                returnApply.setHandleTime(new Date());
                returnApply.setHandleMan(statusParam.getHandleMan());
                returnApply.setHandleNote(statusParam.getHandleNote());
        }

        result = baseMapper.updateById(returnApply);
        return result;

    }

//    private void rebates(Long id, Integer status, ShopOrderReturnApply shopOrderReturnApply) {
//        List<ShopOrderDelivery> shopOrderDeliveries = iShopOrderDeliveryService.getByRefunId(shopOrderReturnApply.getId());
//        ShopOrderDelivery shopOrderDelivery = shopOrderDeliveries.get(0);
//        if (shopOrderReturnApply != null) {
//            ShopOrder shopOrder = iShopOrderService.getById(shopOrderReturnApply.getOrderId());
//            if (shopOrder != null
//                    && shopOrder.getIsPartDelivery().equals("1")) { //部分退款
//                if ((shopOrderDelivery.getDeliveryStatus().equals(DeliveryEnums.SHIPPING.getCode()) || shopOrderDelivery.getDeliveryStatus().equals(DeliveryEnums.PAYMENTED.getCode())) && (status.equals(RefundStatusEnum.REVIEW_PASS.getCode()) || status.equals(RefundStatusEnum.REFUND_SUCCESS.getCode()))) {
//
//                    //修改发货状态和退款申请
//                    if (shopOrderDelivery.getDeliveryStatus().equals(DeliveryEnums.PAYMENTED.getCode()) && status.equals(RefundStatusEnum.REVIEW_PASS.getCode())) {
//                        shopOrderDelivery.setDeliveryStatus(DeliveryEnums.CANCEL.getCode());
//                        shopOrderReturnApply.setStatus(RefundStatusEnum.REFUND_SUCCESS.getCode());
//                        iShopOrderDeliveryService.updateById(shopOrderDelivery);
//                        ShopOrderDelivery shopOrderDeliveryCopy = new ShopOrderDelivery();
//                        BeanUtils.copyProperties(shopOrderDelivery, shopOrderDeliveryCopy);
//                        shopOrderDeliveryCopy.setDeliveryStatus(DeliveryEnums.PAYMENTED.getCode());
//                        shopOrderDeliveryCopy.setOrderRefundId(null);
//                        shopOrderDeliveryCopy.setWaybillNumber(null);
//                        iShopOrderDeliveryService.save(shopOrderDeliveryCopy);
//                    } else if (shopOrderDelivery.getDeliveryStatus().equals(DeliveryEnums.SHIPPING.getCode()) && status.equals(RefundStatusEnum.REFUND_SUCCESS.getCode())) {
//                        shopOrderDelivery.setDeliveryStatus(DeliveryEnums.CANCEL.getCode());
//                        shopOrderReturnApply.setStatus(RefundStatusEnum.REFUND_SUCCESS.getCode());
//                        iShopOrderDeliveryService.updateById(shopOrderDelivery);
//                        ShopOrderDelivery shopOrderDeliveryCopy = new ShopOrderDelivery();
//                        BeanUtils.copyProperties(shopOrderDelivery, shopOrderDeliveryCopy);
//                        shopOrderDeliveryCopy.setDeliveryStatus(DeliveryEnums.PAYMENTED.getCode());
//                        shopOrderDeliveryCopy.setOrderRefundId(null);
//                        shopOrderDeliveryCopy.setWaybillNumber(null);
//                        iShopOrderDeliveryService.save(shopOrderDeliveryCopy);
//                    }
//                } else {
//                    if (status.equals(6)) {
//                        shopOrderReturnApply.setStatus(RefundStatusEnum.REFUND_SUCCESS.getCode());
//                        shopOrderDelivery.setDeliveryStatus(DeliveryEnums.CANCEL.getCode());
//                        iShopOrderDeliveryService.updateById(shopOrderDelivery);
//                    } else {
//                        if (status.equals(RefundStatusEnum.REFUND_SUCCESS.getCode())) {
//                            shopOrderReturnApply.setStatus(RefundStatusEnum.PRODUCT_RETURN.getCode());
//                        }
//                    }
//                }
//            } else if (shopOrder != null
//                    && shopOrder.getIsPartDelivery().equals("0")) { //全额退款
//
//                if (status.equals(6)) {
//                    shopOrderReturnApply.setStatus(RefundStatusEnum.REFUND_SUCCESS.getCode());
//                    shopOrderDelivery.setDeliveryStatus(DeliveryEnums.CANCEL.getCode());
//                    iShopOrderDeliveryService.updateById(shopOrderDelivery);
//                } else {
//                    if (status.equals(RefundStatusEnum.REFUND_SUCCESS.getCode()) && shopOrderDelivery.getDeliveryStatus().equals(DeliveryEnums.PAYMENTED.getCode())) {
//                        shopOrderReturnApply.setStatus(RefundStatusEnum.REFUND_SUCCESS.getCode());
//                        shopOrderDelivery.setDeliveryStatus(DeliveryEnums.CANCEL.getCode());
//                        iShopOrderDeliveryService.updateById(shopOrderDelivery);
//                    } else if (status.equals(RefundStatusEnum.REFUND_SUCCESS.getCode())) {
//                        shopOrderReturnApply.setStatus(RefundStatusEnum.PRODUCT_RETURN.getCode());
//                    }
//                }
//            }
//        }
//    }

    private Map<String, BigDecimal> getAmount(Long orderId, String[] returnItemArray) {
        ShopOrder order = this.shopOrderService.getById(orderId);
        //获取当前订单汇总
        BigDecimal refundProductPriceSum = this.refundProductPriceSum(returnItemArray);

        //refundProductPriceSum/order.getTotalAmount() 总价/单价 = 件数 四舍五入,保留7位小数
        BigDecimal refundPercent = this.calculateRefundPercent(refundProductPriceSum, order.getTotalAmount());
        //折扣积分 *件数
        Long integration = order.getIntegration();
        if (integration == null) {
            integration = 0L;
        }
        BigDecimal refundIntegration = new BigDecimal(integration).multiply(refundPercent);
        BigDecimal refundCouponAmount = this.calculateRefundCouponAmount(returnItemArray);
        BigDecimal refundMemberDiscountAmount = CommonUtils.amountNotNullHandle(order.getMemberDiscountAmount()).multiply(refundPercent);
        BigDecimal refundIntegrationAmount = CommonUtils.amountNotNullHandle(order.getIntegrationAmount()).multiply(refundPercent);
//        BigDecimal refundTax = order.getTax().multiply(refundPercent);

        BigDecimal refundDiscountAmount = refundCouponAmount.add(refundMemberDiscountAmount).add(refundIntegrationAmount);
//        BigDecimal refundAmount = refundProductPriceSum.subtract(refundDiscountAmount).add(refundTax); // 不含邮费
        //退款金额为实际支付金额
        BigDecimal refundAmount = order.getPayAmount();

        Map<String, BigDecimal> resultMap = new HashMap<>(4);
        resultMap.put("refundAmount", refundAmount.setScale(2, RoundingMode.HALF_UP));
        resultMap.put("integration", refundIntegration.setScale(0, RoundingMode.HALF_UP));
        resultMap.put("refundDiscountAmount", refundDiscountAmount.setScale(2, RoundingMode.HALF_UP));
        resultMap.put("refundPercent", refundPercent);
        resultMap.put("refundProductPriceSum", refundProductPriceSum);

        return resultMap;
    }

    private BigDecimal refundProductPriceSum(String[] returnItemArray) {
        BigDecimal refundProductPriceSum = BigDecimal.ZERO;
        if (returnItemArray != null && returnItemArray.length > 0) {
            for (String returnItemString : returnItemArray) {
                String[] returnItemStringArray = returnItemString.split("_");
                Long orderItemId = Long.parseLong(returnItemStringArray[0]);
                BigDecimal returnCount = new BigDecimal(returnItemStringArray[1]);
                ShopOrderItem orderItem = this.shopOrderItemService.getById(orderItemId);
                refundProductPriceSum = refundProductPriceSum.add(orderItem.getProductPrice().multiply(returnCount));
            }
        }
        return refundProductPriceSum;
    }

    private BigDecimal calculateRefundPercent(BigDecimal refundProductPriceSum, BigDecimal productPriceSum) {
        return refundProductPriceSum.divide(productPriceSum, 7, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateRefundCouponAmount(String[] returnItemArrayStringList) {
        BigDecimal refundCouponAmount = BigDecimal.ZERO;
        if (returnItemArrayStringList != null && returnItemArrayStringList.length > 0) {
            for (String returnItemArrayString : returnItemArrayStringList) {
                String[] returnItemArray = returnItemArrayString.split("_");
                Long orderItemId = Long.parseLong(returnItemArray[0]);
                BigDecimal returnCount = new BigDecimal(returnItemArray[1]);

                ShopOrderItem orderItem = this.shopOrderItemService.getById(orderItemId);
                if (orderItem != null && (orderItem.getCouponAmount() != null && orderItem.getCouponAmount().signum() > 0)) {
                    BigDecimal couponAmountPerProduct = orderItem.getCouponAmount().divide(new BigDecimal(orderItem.getProductQuantity()), 7, RoundingMode.HALF_UP);
                    refundCouponAmount = refundCouponAmount.add(couponAmountPerProduct.multiply(returnCount));
                }
            }
        }
        return refundCouponAmount;
    }

    private String[] getReturnItemArr(List<ShopOrderItem> shopOrderItems) {
        List<String> arrList = new ArrayList<>();
        for (ShopOrderItem shopOrderItem : shopOrderItems) {
            String arr = shopOrderItem.getId() + "_" + shopOrderItem.getProductQuantity();
            arrList.add(arr);
        }
        String[] returnItemArr = new String[arrList.size()];
        return arrList.toArray(returnItemArr);
    }

    private BigDecimal calculateRefundCouponAmount(ShopPortionReturnProduct returnProduct, ShopOrderItem product) {
        BigDecimal refundCouponAmount = BigDecimal.ZERO;
        Long returnCount = returnProduct.getProductCount();
        Long purchaseCount = product.getProductQuantity();
        BigDecimal itemCouponAmount = product.getCouponAmount();
        if (itemCouponAmount != null && itemCouponAmount.signum() > 0) {
            // 每件商品优惠券金额
            BigDecimal couponAmountPerProduct = itemCouponAmount.divide(new BigDecimal(purchaseCount), 7, RoundingMode.HALF_UP);
            refundCouponAmount = couponAmountPerProduct.multiply(new BigDecimal(returnCount)).setScale(2, RoundingMode.HALF_UP);
        }
        return refundCouponAmount;
    }
}
