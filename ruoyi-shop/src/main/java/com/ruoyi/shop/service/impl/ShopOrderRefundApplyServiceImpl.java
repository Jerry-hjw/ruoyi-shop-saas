package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.erp.common.enums.DeliveryEnums;
import com.ruoyi.shop.common.enums.*;
import com.ruoyi.shop.domain.*;
import com.ruoyi.shop.handler.RefundOverseaStockOnlineHandler;
import com.ruoyi.shop.handler.RefundStockHandler;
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

@Service("shopOrderRefundApplyService")
public class ShopOrderRefundApplyServiceImpl extends ServiceImpl<ShopOrderReturnApplyMapper, ShopOrderReturnApply> implements IShopOrderReturnApplyService {
    @Autowired
    private IShopOrderService shopOrderService;
    @Autowired
    private IShopOrderItemService shopOrderItemService;
    @Autowired
    private IShopMemberService shopMemberService;
    @Autowired
    private IShopPortionReturnProductService shopPortionReturnProductService;
    //    @Autowired
//    private TakeDeliveryTools takeDeliveryTools;
    @Autowired
    private RefundStockHandler refundStockHandler;
    @Autowired
    private RefundOverseaStockOnlineHandler refundOverseaStockOnlineHandler;
    @Autowired
    private IShopOrderWarehouseProductsService shopOrderWarehouseProductsService;
    @Autowired
    private IShopPortionReturnProductRfidService shopPortionReturnProductRfidService;
    @Autowired
    private IShopOrderDeliveryService shopOrderDeliveryService;

    @Autowired
    private IShopOrderDeliveryItemService shopOrderDeliveryItemService;
    @Autowired
    private TakeDeliveryTools takeDeliveryTools;

    @Override
    @Transactional(rollbackFor = RuntimeException.class)
    public int updateStatus(Long id, UpdateOrderStatusModel statusParam) {
        Integer status = statusParam.getStatus();
        ShopOrderReturnApply returnApply = this.getById(id);
        ShopOrder order = shopOrderService.getById(returnApply.getOrderId());
        RefundStatusEnum refundStatusEnum = RefundStatusEnum.getByValue(status);
        switch (Objects.requireNonNull(refundStatusEnum)) {
            case REVIEW_PASS:
                //审核通过
                returnApply.setStatus(RefundStatusEnum.REVIEW_PASS.getCode());
                returnApply.setHandleTime(new Date());
                returnApply.setHandleMan(statusParam.getHandleMan());
                returnApply.setHandleNote(statusParam.getHandleNote());
                List<ShopOrderItem> shopOrderItemList = shopOrderItemService.list(new LambdaQueryWrapper<ShopOrderItem>().eq(ShopOrderItem::getOrderId, order.getId()));

                if (SourceTypeEnum.OFFLINE.getCode().equals(order.getSourceType())) {
                    //线下订单
                    returnApply.setStatus(RefundStatusEnum.PRODUCT_RETURN.getCode());
                    //将产生退货单RFID明细
                    this.saveReturnProductRfid(returnApply);
                    //国内退货审批通过，记录订单商品的退回数量 ,全退
                    for (ShopOrderItem orderItem : shopOrderItemList) {
//                        shopOrderItemService.updateProductReturnQty(orderItem.getId(), orderItem.getProductQuantity().intValue());
                        orderItem.setProductReturnQty((int) (orderItem.getProductReturnQty() + orderItem.getProductQuantity()));
                    }
                    shopOrderItemService.updateBatchById(shopOrderItemList);
                    //减销量
                    refundStockHandler.productSalesVolumeUp(shopOrderItemList);
                } else {
                    if (WarehouseTypeEnum.DOMESTIC.getCode().equals(order.getWarehouseType())) {
                        for (ShopOrderItem orderItem : shopOrderItemList) {
                            orderItem.setProductReturnQty((int) (orderItem.getProductReturnQty() + orderItem.getProductQuantity()));
                            List<ShopOrderDeliveryItemSendMailDomain> deliveryItems = shopOrderDeliveryItemService.getOrderItemByOrderId(order.getId());
                            for (ShopOrderDeliveryItemSendMailDomain deliveryItem : deliveryItems) {
                                if (Objects.equals(orderItem.getProductId(), deliveryItem.getProductId())) {
                                    orderItem.setToOutQty(deliveryItem.getToOutQty());
                                    orderItem.setOutQty(deliveryItem.getOutQty());
                                }
                            }

                        }
                        shopOrderItemService.updateBatchById(shopOrderItemList);
                        ShopOrderDelivery shopOrderDeliveries = shopOrderDeliveryService.getByOrderId(order.getId()).get(0);
                        Long deliveryID = shopOrderDeliveries.getId();
                        this.saveReturnProductRfid(returnApply);
                        refundStockHandler.handle(shopOrderItemList, returnApply, deliveryID);
                        shopOrderDeliveries.setDeliveryStatus(DeliveryEnums.CANCEL.getCode());
                        shopOrderDeliveryService.updateById(shopOrderDeliveries);
                    } else {
                        List<ShopPortionReturnProduct> shopPortionReturnProductList = shopPortionReturnProductService.getPortionReturnProductListByApplyId(id);
                        checkRefund(shopOrderItemList, shopPortionReturnProductList);
                        refundOverseaStockOnlineHandler.handleOrderReturnInventory(shopOrderItemList, returnApply, shopPortionReturnProductList);
                        returnApply.setStatus(RefundStatusEnum.PENDING_REFUND.getCode());
                        returnApply.setHandleTime(new Date());
                    }
                }

                break;
            case PRODUCT_RETURN:
                //商品寄回
                returnApply.setStatus(RefundStatusEnum.PRODUCT_RETURN.getCode());
                returnApply.setReceiveTime(new Date());
                returnApply.setReceiveMan(statusParam.getReceiveMan());
                returnApply.setReceiveNote(statusParam.getReceiveNote());
                break;
            case REVIEW_REJECT:
                //审核拒绝
                returnApply.setStatus(RefundStatusEnum.REVIEW_REJECT.getCode());
                returnApply.setHandleTime(new Date());
                returnApply.setHandleMan(statusParam.getHandleMan());
                returnApply.setHandleNote(statusParam.getHandleNote());
                baseMapper.updateById(returnApply);

                order.setIsAfterSaleServiceProcessing(0);
                this.shopOrderService.updateById(order);
                if (this.takeDeliveryTools.isNeedResetRefundType(order.getId())) {
                    this.shopOrderService.resetRefundType(order); // 将 refundType 设为 null
                }
                break;
            case REFUND_FAIL:
                //退款失败
                returnApply.setId(id);
                returnApply.setStatus(RefundStatusEnum.REFUND_FAIL.getCode());
                returnApply.setHandleTime(new Date());
                returnApply.setHandleMan(statusParam.getHandleMan());
                returnApply.setHandleNote(statusParam.getHandleNote());
            case REFUND_SUCCESS:
                returnApply.setId(id);
                returnApply.setStatus(RefundStatusEnum.REFUND_SUCCESS.getCode());
                returnApply.setHandleTime(new Date());
                returnApply.setHandleMan(statusParam.getHandleMan());
                returnApply.setHandleNote(statusParam.getHandleNote());
        }
        return baseMapper.updateById(returnApply);
    }

    private void checkRefund(List<ShopOrderItem> shopOrderItemList, List<ShopPortionReturnProduct> shopPortionReturnProductList) {
        ShopPortionReturnProductRfid shopPortionReturnProductRfid;
        List<ShopPortionReturnProductRfid> shopPortionReturnProductRfidList = new ArrayList<>();
        long ApplyRefundQty, RefundableQty;
        ShopOrderItem shopOrderItem;
        List<ShopOrderItem> shopOrderItemUpdateList = new ArrayList<>();
        ShopOrderWarehouseProducts shopOrderWarehouseProducts;
        for (ShopPortionReturnProduct shopPortionReturnProduct : shopPortionReturnProductList) {
            ApplyRefundQty = shopPortionReturnProduct.getProductCount();
            shopOrderItem = getShopOrderItem(shopOrderItemList, shopPortionReturnProduct.getShopItemId());
            if (shopOrderItem == null) {
                throw new RuntimeException("对不起，找不到相关的订单记录：" + shopPortionReturnProduct.getShopItemId());
            }
            RefundableQty = shopOrderItem.getProductQuantity() - shopOrderItem.getProductDeliveryQty() - shopOrderItem.getProductReturnQty();
            if (ApplyRefundQty > RefundableQty) {
                throw new RuntimeException("商品:" + shopOrderItem.getProductId() + "的退货数量：" + ApplyRefundQty + " 不能大于可退货数量：" + RefundableQty);
            }
            // List<ShopOrderWarehouseProducts> shopOrderWarehouseProductsList = shopOrderWarehouseProductsService.getListByOrderItemIdWithNoRefund(shopPortionReturnProduct.getShopItemId());
            List<ShopOrderWarehouseProducts> shopOrderWarehouseProductsList = shopOrderWarehouseProductsService.getListByOrderItemIdWithNoRefundTwo(shopPortionReturnProduct.getShopItemId());

//            if (shopOrderWarehouseProductsList.size()!= (int)RefundableQty){
//                throw new RuntimeException("对不起，商品:"+shopOrderItem.getProductId()+"可退货数量和实际库存不符合");
//            }
            for (int j = 0; j < ApplyRefundQty; j++) {
                shopOrderWarehouseProducts = shopOrderWarehouseProductsList.get(j);
                shopPortionReturnProductRfid = new ShopPortionReturnProductRfid();
                shopPortionReturnProductRfid.setPortionReturnProductId(shopPortionReturnProduct.getId());
                shopPortionReturnProductRfid.setRfid(shopOrderWarehouseProducts.getRfid());
                shopPortionReturnProductRfidList.add(shopPortionReturnProductRfid);
            }
            shopOrderItem.setProductReturnQty((int) (shopOrderItem.getProductReturnQty() + ApplyRefundQty));
            shopOrderItemUpdateList.add(shopOrderItem);

        }
        shopPortionReturnProductRfidService.saveBatch(shopPortionReturnProductRfidList);
        shopOrderItemService.updateBatchById(shopOrderItemUpdateList);
    }

//    /**
//     * 检查退货数量并更新订单商品的已退货数量(shop_order_item.product_return_qty)
//     * @param shopOrderItemList
//     * @param shopPortionReturnProductList
//     */
//    private void checkRefundZheng(List<ShopOrderItem> shopOrderItemList,List<ShopPortionReturnProduct> shopPortionReturnProductList) {
//        ShopPortionReturnProductRfid shopPortionReturnProductRfid;
//        List<ShopPortionReturnProductRfid> shopPortionReturnProductRfidList=new ArrayList<>();
//        long applyRefundQty,refundableQty;
//        ShopOrderItem shopOrderItem;
//        List<ShopOrderItem> shopOrderItemUpdateList=new ArrayList<>();
//        ShopOrderWarehouseProducts shopOrderWarehouseProducts;
//        for (ShopPortionReturnProduct shopPortionReturnProduct : shopPortionReturnProductList) {
//            applyRefundQty=shopPortionReturnProduct.getProductCount();
//            shopOrderItem = getShopOrderItem(shopOrderItemList, shopPortionReturnProduct.getShopItemId());
//            if(shopOrderItem==null){
//                throw new RuntimeException("对不起，找不到相关的订单记录："+shopPortionReturnProduct.getShopItemId());
//            }
////            refundableQty = shopOrderItem.getProductQuantity() - shopOrderItem.getProductDeliveryQty() - shopOrderItem.getProductReturnQty();
////
////            if (refundableQty <= 0) {
////                throw new RuntimeException("此商品已退货完成或退货数据异常，请检查: "+shopPortionReturnProduct.getProductName());
////            }
//            refundableQty = shopPortionReturnProduct.getProductCount();
//
//            // List<ShopOrderWarehouseProducts> shopOrderWarehouseProductsList = shopOrderWarehouseProductsService.getListByOrderItemIdWithNoRefund(shopPortionReturnProduct.getShopItemId());
//            List<ShopOrderWarehouseProducts> shopOrderWarehouseProductsList = shopOrderWarehouseProductsService.getOrderRfidListByOrderItemId(shopPortionReturnProduct.getShopItemId());
//
//            if (shopOrderWarehouseProductsList.size() < refundableQty) {
//                throw new RuntimeException("对不起，商品:" + shopOrderItem.getProductId() + "可退货数量和实际库存不符合");
//            }
////            if (shopOrderWarehouseProductsList.size()!= (int)RefundableQty){
////                throw new RuntimeException("对不起，商品:"+shopOrderItem.getProductId()+"可退货数量和实际库存不符合");
////            }
//            for (int j = 0; j < refundableQty; j++) {
//                shopOrderWarehouseProducts = shopOrderWarehouseProductsList.get(j);
//                shopPortionReturnProductRfid = new ShopPortionReturnProductRfid();
//                shopPortionReturnProductRfid.setPortionReturnProductId(shopPortionReturnProduct.getId());
//                shopPortionReturnProductRfid.setRfid(shopOrderWarehouseProducts.getRfid());
//                shopPortionReturnProductRfidList.add(shopPortionReturnProductRfid);
//            }
//            shopOrderItem.setProductReturnQty((int) (shopOrderItem.getProductReturnQty() + refundableQty));
//            shopOrderItemUpdateList.add(shopOrderItem);
//
//        }
//        shopPortionReturnProductRfidService.saveBatch(shopPortionReturnProductRfidList);
//        shopOrderItemService.updateBatchById(shopOrderItemUpdateList);
//    }

    private ShopOrderItem getShopOrderItem(List<ShopOrderItem> shopOrderItemList, long itemID) {
        ShopOrderItem resultItem = null;
        for (ShopOrderItem shopOrderItem : shopOrderItemList) {
            if (shopOrderItem.getId() == itemID) {
                resultItem = shopOrderItem;
                break;
            }
        }
        return resultItem;
    }

    public void saveReturnProductRfid(ShopOrderReturnApply shopOrderReturnApply) {
        List<ShopPortionReturnProduct> shopPortionReturnProductList = shopPortionReturnProductService.getPortionReturnProductListByApplyId(shopOrderReturnApply.getId());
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
        }
        shopPortionReturnProductRfidService.saveBatch(shopPortionReturnProductRfidList);
    }

    @Override
    public ShopOrderReturnApply getOrderReturnApplyDetailsData(Long id) {
        return baseMapper.getOrderReturnApplyDetailsData(id);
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
        LambdaQueryWrapper<ShopOrderReturnApply> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopOrderReturnApply::getOrderId, orderId);
        lqw.ne(ShopOrderReturnApply::getStatus, RefundStatusEnum.REVIEW_REJECT.getCode());
        return this.getOne(lqw);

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
        Map<String, BigDecimal> map = getAmount(shopOrder, shopOrderItemList);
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
        shopOrderReturnApply.setStatus(RefundStatusEnum.REVIEW.getCode());

        Date createDate = new Date();
        BigDecimal refundUnitCost = BigDecimal.ZERO;
        List<ShopPortionReturnProduct> shopPortionReturnProductList = new ArrayList<>();
        ShopPortionReturnProduct shopPortionReturnProduct;
        for (ShopOrderItem shopOrderItem : shopOrderItemList) {
            shopPortionReturnProduct = new ShopPortionReturnProduct();
            shopPortionReturnProduct.setOrderId(shopOrder.getId());
//            shopPortionReturnProduct.setReturnApplyId(shopOrderReturnApply.getId());
            shopPortionReturnProduct.setProductId(shopOrderItem.getProductId());
            shopPortionReturnProduct.setProductPic(shopOrderItem.getProductPic());
            shopPortionReturnProduct.setProductName(shopOrderItem.getProductName());
            shopPortionReturnProduct.setProductAttr(shopOrderItem.getProductAttr());
            shopPortionReturnProduct.setProductCount(shopOrderItem.getProductQuantity());
            shopPortionReturnProduct.setProductBrand(shopOrderItem.getProductBrand());
            shopPortionReturnProduct.setProductPrice(shopOrderItem.getProductPrice());
            shopPortionReturnProduct.setCreateTime(createDate);
            shopPortionReturnProduct.setShopItemId(shopOrderItem.getId());
            shopPortionReturnProduct.setCouponAmount(calculateItemRefundCoupon(shopOrderItem, shopPortionReturnProduct.getProductCount()));
            shopPortionReturnProductList.add(shopPortionReturnProduct);
            refundUnitCost = refundUnitCost.add(shopOrderItem.getUnitCost().multiply(new BigDecimal(shopOrderItem.getProductQuantity()))).setScale(2, RoundingMode.HALF_UP);
        }
        shopOrderReturnApply.setRefundUnitCost(refundUnitCost);
        super.save(shopOrderReturnApply);
        long ReturnApplyId = shopOrderReturnApply.getId();
        for (ShopPortionReturnProduct portionReturnProduct : shopPortionReturnProductList) {
            portionReturnProduct.setReturnApplyId(ReturnApplyId);
        }
        shopPortionReturnProductService.saveBatch(shopPortionReturnProductList);
        shopOrder.setRefundType(RefundTypeEnum.RETURN_ALL.getCode());
        shopOrder.setIsAfterSaleServiceProcessing(1);
        shopOrderService.updateById(shopOrder);
    }

    private Map<String, BigDecimal> getAmount(ShopOrder order, List<ShopOrderItem> shopOrderItems) {
        //获取当前订单汇总

        BigDecimal refundProductPriceSum = this.refundProductPriceSum(shopOrderItems);

        //refundProductPriceSum/order.getTotalAmount() 总价/单价 = 件数 四舍五入,保留7位小数
        BigDecimal refundPercent;
        refundPercent = refundProductPriceSum.divide(order.getTotalAmount(), 7, RoundingMode.HALF_UP);
        //折扣积分 *件数
        Long integration = order.getIntegration();
        if (integration == null) {
            integration = 0L;
        }
        BigDecimal refundIntegration = new BigDecimal(integration).multiply(refundPercent);
        BigDecimal refundCouponAmount = this.calculateRefundCouponAmount(shopOrderItems);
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

    private BigDecimal calculateItemRefundCoupon(ShopOrderItem product, long returnQty) {
        BigDecimal refundCouponAmount = BigDecimal.ZERO;
        Long purchaseCount = product.getProductQuantity();
        BigDecimal itemCouponAmount = product.getCouponAmount();
        if (itemCouponAmount != null && itemCouponAmount.signum() > 0) {
            // 每件商品优惠券金额
            BigDecimal couponAmountPerProduct = itemCouponAmount.divide(new BigDecimal(purchaseCount), 7, RoundingMode.HALF_UP);
            refundCouponAmount = couponAmountPerProduct.multiply(new BigDecimal(returnQty)).setScale(2, RoundingMode.HALF_UP);
        }
        return refundCouponAmount;
    }


    private BigDecimal calculateRefundCouponAmount(List<ShopOrderItem> shopOrderItems) {
        BigDecimal refundCouponAmount = BigDecimal.ZERO;
        BigDecimal returnQty;
        for (ShopOrderItem shopOrderItem : shopOrderItems) {
            if (shopOrderItem.getCouponAmount() != null && shopOrderItem.getCouponAmount().signum() > 0) {
                BigDecimal couponAmountPerProduct = shopOrderItem.getCouponAmount().divide(new BigDecimal(shopOrderItem.getProductQuantity()), 7, RoundingMode.HALF_UP);
                returnQty = BigDecimal.valueOf(shopOrderItem.getProductQuantity());
                refundCouponAmount = refundCouponAmount.add(couponAmountPerProduct.multiply(returnQty));
            }
        }
        return refundCouponAmount;
    }

    private BigDecimal refundProductPriceSum(List<ShopOrderItem> shopOrderItems) {
        BigDecimal refundProductPriceSum = BigDecimal.ZERO;
        for (ShopOrderItem shopOrderItem : shopOrderItems) {
            refundProductPriceSum = refundProductPriceSum.add(shopOrderItem.getProductPrice().multiply(BigDecimal.valueOf(shopOrderItem.getProductQuantity())));

        }
        return refundProductPriceSum;
    }
}
