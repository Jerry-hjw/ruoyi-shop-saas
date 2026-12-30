package com.ruoyi.shop.handler;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.DLock;
import com.ruoyi.erp.common.constant.CacheKeyConstant;
import com.ruoyi.erp.common.enums.*;
import com.ruoyi.model.ShopOrderDeliveryItemModel;
import com.ruoyi.model.domain.ErpStockOut;
import com.ruoyi.model.domain.ErpWarehouseProducts;
import com.ruoyi.erp.handler.InventoryHandler;
import com.ruoyi.erp.handler.SubInventoryHandler;
import com.ruoyi.erp.mapper.ErpStockOutDetailMapper;
import com.ruoyi.erp.mapper.ErpStockOutMapper;
import com.ruoyi.model.StockOutDetailModel;
import com.ruoyi.model.SubInventorModel;
import com.ruoyi.erp.service.IErpStockOutService;
import com.ruoyi.erp.service.IErpWarehouseProductsService;
import com.ruoyi.erp.tools.RfidStatusLogTools;
import com.ruoyi.shop.common.enums.OrderWarehoustProductRefundTypeEnum;
import com.ruoyi.shop.common.enums.ProductType;
import com.ruoyi.shop.common.enums.RefundStatusEnum;
import com.ruoyi.shop.common.enums.WarehouseTypeEnum;
import com.ruoyi.shop.domain.*;
import com.ruoyi.shop.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.*;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component
public class RefundStockHandler extends Handler {
    private final ErpStockOutDetailMapper erpStockOutDetailMapper;
    private final ErpStockOutMapper erpStockOutMapper;
    //    private final IErpWarehouseService erpWarehouseService;
    //    private final IShopOrderReturnApplyService shopOrderReturnApplyService;
    private final IShopPortionReturnProductService shopPortionReturnProductService;
    //    private final IShopTakeDeliveryItemService shopTakeDeliveryItemService;
    //    private final IShopOrderService shopOrderService;
    private final IShopOrderWarehouseProductsService shopOrderWarehouseProductsService;
    private final IErpWarehouseProductsService erpWarehouseProductsService;
    //    private final IShopPortionReturnProductRfidService shopPortionReturnProductRfidService;
    private final IShopProductService shopProductService;
    private final IShopBondedWarehouseService shopBondedWarehouseService;
    private final IShopDomesticWarehouseService shopDomesticWarehouseService;
    private final IShopOverseasWarehouseService shopOverseasWarehouseService;
    @Qualifier("erpStockOutService")
    private final IErpStockOutService erpStockOutService;
    private final RfidStatusLogTools rfidStatusLogTools;
    private final SubInventoryHandler subInventoryHandler;
    private final InventoryHandler inventoryHandler;

    @DLock(key = CacheKeyConstant.STOCK_LOCK)
    public synchronized void handle(List<ShopOrderItem> orderItemList, ShopOrderReturnApply shopOrderReturnApply, long deliveryID) {
        // 回退流水
        this.handleOrderReturnInventory(orderItemList, shopOrderReturnApply);

        // 更新退货单为待退款
        this.checkStatus(shopOrderReturnApply, deliveryID);

    }

    private void handleOrderReturnInventory(List<ShopOrderItem> orderItemList, ShopOrderReturnApply shopOrderReturnApply) {

        List<ShopPortionReturnProduct> returnProductList = shopPortionReturnProductService.list(new LambdaQueryWrapper<ShopPortionReturnProduct>().eq(ShopPortionReturnProduct::getReturnApplyId, shopOrderReturnApply.getId()));
//        List<ShopOrderItem> needReturnItemList = getNeedReturnItemList(orderItemList, returnProductList);
        int OutQty;
        ShopOrderItem shopOrderItem;
        for (ShopPortionReturnProduct shopPortionReturnProduct : returnProductList) {
            //更新rfid商品相关数据
            OutQty = 0;
                shopOrderItem=getShopOrderItem(orderItemList,shopPortionReturnProduct.getShopItemId());
            Map<String, SubInventorModel> oSubWarehouses = this.updateRfidProduct(shopPortionReturnProduct);
            if (!oSubWarehouses.isEmpty()) {
                SubInventorModel subInventorModel;
                for (Map.Entry<String, SubInventorModel> oitem : oSubWarehouses.entrySet()) {
                    subInventorModel = oitem.getValue();
                    subInventoryHandler.updateSubInventoryAndCreateHistory(
                            subInventorModel.getWarehouseId(),
                            subInventorModel.getWarehouseSubId(),
                            subInventorModel.getProductId(),
                            subInventorModel.getSkuStockId(),
                            SourceTypeEnums.cancelOrder.getCode(),
                            shopOrderReturnApply.getId(),
                            "",
                            subInventorModel.getUnitId(),
                            subInventorModel.getProductType(),
                            subInventorModel.getQty().intValue(),
                            -subInventorModel.getQty().intValue(),
                            0);
                    OutQty += subInventorModel.getQty().intValue();
                }

                inventoryHandler.updateInventoryAndCreateHistory(shopOrderItem.getWarehouseId(),
                        shopPortionReturnProduct.getProductId(), shopPortionReturnProduct.getProductSkuId(), SourceTypeEnums.cancelOrder.getCode(),
                        shopPortionReturnProduct.getOrderId(), "", shopOrderItem.getErpUnitId(), shopOrderItem.getProductType(),
                        OutQty, -OutQty, 0);
            }
            //更新销量
            this.productSalesVolumeUp(shopPortionReturnProduct,shopOrderItem);

        }
    }

    private void checkStatus(ShopOrderReturnApply shopOrderReturnApply, long deliveryID) {
        List<ErpStockOut> listStockOut = erpStockOutService.getListByDeliveryOutBillNumber(shopOrderReturnApply.getOrderSn(), null);
        for (ErpStockOut erpStockOut : listStockOut) {
            if (erpStockOut.getStatus() == StockOutStatusEnum.APPROVED.getCode()) {
                erpStockOut.setStatus(StockOutStatusEnum.CANCELLED.getCode());
                erpStockOutService.updateById(erpStockOut);
                List<StockOutDetailModel> stockOutDetailList = erpStockOutDetailMapper.getStockOutDetailByStockOutId(erpStockOut.getId());
                List<ShopOrderDeliveryItemModel> deliveryItemList = erpStockOutMapper.getOrderDeliveryItemByOrderDeliveryId(erpStockOut.getOrderDeliveryId());
                for (StockOutDetailModel detail : stockOutDetailList) {
                    String detailModeKey = ""+detail.getProductId()+(detail.getSkuStockId() == null ? -1 : detail.getSkuStockId());
                    Integer cancelOutQty = detail.getOutQty();//实际取消可出仓数
                    for (ShopOrderDeliveryItemModel deliveryItemModel : deliveryItemList) {
                        String key = ""+deliveryItemModel.getProductId()+(deliveryItemModel.getProductSkuId() == null ? -1 : deliveryItemModel.getProductSkuId());
                        if (detailModeKey.equals(key)) {
                            if(cancelOutQty > 0) {//分配完的就不继续了
                                Integer itemOutQty = deliveryItemModel.getOutQty();
                                if(itemOutQty <= 0) continue;
                                if (cancelOutQty >= itemOutQty) {
                                    deliveryItemModel.setOutQty(0);
                                    deliveryItemModel.setToOutQty(deliveryItemModel.getToOutQty()+itemOutQty);
                                    cancelOutQty -= itemOutQty;
                                } else {
                                    deliveryItemModel.setOutQty(itemOutQty-cancelOutQty);
                                    deliveryItemModel.setToOutQty(deliveryItemModel.getToOutQty()+cancelOutQty);
                                    cancelOutQty = 0;
                                }
                                erpStockOutMapper.updateShopOrderDeliveryItem(deliveryItemModel.getId(),
                                        deliveryItemModel.getToOutQty(), deliveryItemModel.getOutQty());
                            }
                        }
                    }
                }

            } else if (erpStockOut.getStatus() == StockOutStatusEnum.CAREATED.getCode()) {
                erpStockOut.setStatus(StockOutStatusEnum.CANCELLED.getCode());
                erpStockOutService.updateById(erpStockOut);
            }
        }
        if (deliveryID > 0) {
            if (erpStockOutMapper.getOutedProductCount(deliveryID) > 0) {
                shopOrderReturnApply.setStatus(RefundStatusEnum.PRODUCT_RETURN.getCode());
            } else {
                shopOrderReturnApply.setStatus(RefundStatusEnum.PENDING_REFUND.getCode());
            }
            shopOrderReturnApply.setHandleTime(new Date());
        }

    }
//
//    private List<ShopOrderItem> getNeedReturnItemList(List<ShopOrderItem> orderItemList, List<ShopPortionReturnProduct> returnProductList) {
//        List<ShopOrderItem> orderItems = new ArrayList<>();
//        for (ShopOrderItem shopOrderItem : orderItemList) {
//            for (ShopPortionReturnProduct returnProduct : returnProductList) {
//                if (shopOrderItem.getId().equals(returnProduct.getShopItemId())) {
//                    shopOrderItem.setProductQuantity(returnProduct.getProductCount());
//                    shopOrderItem.setPortionReturnProductId(returnProduct.getId());
//                    orderItems.add(shopOrderItem);
//                }
//            }
//        }
//        return orderItems;
//    }

    private ShopOrderItem getShopOrderItem(List<ShopOrderItem> shopOrderItemList,long itemID){
        ShopOrderItem resultItem=null;
        for (ShopOrderItem shopOrderItem : shopOrderItemList) {
            if (shopOrderItem.getId()==itemID){
                resultItem=shopOrderItem;
                break;
            }
        }
        return resultItem;
    }
    /**
     * 处理rfid表数据
     */
    @DLock(key = CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE)
    public Map<String, SubInventorModel> updateRfidProduct(ShopPortionReturnProduct shopPortionReturnProduct) {
        //取出跟订单商品所有的rfid商品
        Map<String, SubInventorModel> map = new HashMap<>();

        List<ShopOrderWarehouseProducts> shopOrderWarehouseProductsList = shopOrderWarehouseProductsService.getListByOrderItemIdAndStatus(shopPortionReturnProduct.getShopItemId(), WarehouseProductsStatusEnum.TO_OUT.getCode());

        if (shopOrderWarehouseProductsList == null || shopOrderWarehouseProductsList.isEmpty()) {
            return map;
        }
        String SubWarehouseKey;
        SubInventorModel subInventorModel;
        List<ErpWarehouseProducts> erpWarehouseProductsList = new ArrayList<>();
        for (ShopOrderWarehouseProducts shopOrderWarehouseProducts : shopOrderWarehouseProductsList) {
            shopOrderWarehouseProducts.setIsRefund(OrderWarehoustProductRefundTypeEnum.Y.getCode());
            ErpWarehouseProducts erpWarehouseProducts = erpWarehouseProductsService.getById(shopOrderWarehouseProducts.getWarehouseProductsId());
            Long logId = this.rfidStatusLogTools.save(erpWarehouseProducts, "销售退货回滚状态(原)", RfidStatusLogOperateTypeEnum.SALE.getCode(), shopPortionReturnProduct.getOrderId().toString());

            updateRfidStatus(erpWarehouseProducts);
            erpWarehouseProducts.setLiquidationStatus(WarehouseProductsLiquidationStatusEnum.PENDING.getCode());
            erpWarehouseProducts.setUpdateTime(new Date());
            erpWarehouseProducts.setSalesTime(null);
            //更新rfid表和删除订单商品表的关联表数据
            erpWarehouseProductsList.add(erpWarehouseProducts);

            this.rfidStatusLogTools.save(erpWarehouseProducts, "销售退货回滚状态(新)", RfidStatusLogOperateTypeEnum.SALE.getCode(), shopPortionReturnProduct.getOrderId().toString(), logId);

//            shopPortionReturnProductRfidService.saveByRfid(shopOrderItem.getPortionReturnProductId(), erpWarehouseProducts.getRfid());
            SubWarehouseKey = erpWarehouseProducts.getSubwarehouseKey();
            subInventorModel = map.get(SubWarehouseKey);
            if (subInventorModel == null) {
                subInventorModel = new SubInventorModel(erpWarehouseProducts.getWarehouseId(), erpWarehouseProducts.getWarehouseSubId(),
                        erpWarehouseProducts.getProductId(), erpWarehouseProducts.getSkuStockId(), 1L, erpWarehouseProducts.getUnitId(),
                        erpWarehouseProducts.getProductType());
                map.put(SubWarehouseKey, subInventorModel);
            } else {
                subInventorModel.setQty(subInventorModel.getQty() + 1);
            }
        }
        shopOrderWarehouseProductsService.updateBatchById(shopOrderWarehouseProductsList);
        erpWarehouseProductsService.updateBatchById(erpWarehouseProductsList);
        return map;
    }

    private void updateRfidStatus(ErpWarehouseProducts erpWarehouseProducts) {
        ShopProduct product = this.shopProductService.getById(erpWarehouseProducts.getProductId());
        int warehouseProductType = erpWarehouseProducts.getWarehouseProductType();
        if (warehouseProductType == WarehouseProductTypeEnum.COMMON.getCode()) {
            erpWarehouseProducts.setStatus(WarehouseProductsStatusEnum.TO_SALE.getCode());
        } else if (warehouseProductType == WarehouseProductTypeEnum.ACTIVITY.getCode()
                || warehouseProductType == WarehouseProductTypeEnum.SECKILL.getCode()) {
            if (product.getProductType() == ProductType.SINGPRODUCT.getCode().intValue()) {
                erpWarehouseProducts.setStatus(WarehouseProductsStatusEnum.TO_SALE.getCode());
                erpWarehouseProducts.setWarehouseProductType(WarehouseProductTypeEnum.COMMON.getCode());
            } else {
                erpWarehouseProducts.setStatus(WarehouseProductsStatusEnum.TO_SALE.getCode());
                erpWarehouseProducts.setWarehouseProductType(WarehouseProductTypeEnum.COMBIN.getCode());
            }
        }
    }


    public void productSalesVolumeUp(List<ShopOrderItem> shopOrderItemList) {
        for (ShopOrderItem shopOrderItem : shopOrderItemList) {
            productSalesVolumeUp(shopOrderItem);
        }
    }

    public void productSalesVolumeUp(ShopOrderItem orderItem) {
        shopProductService.addSale(orderItem.getProductId(), -orderItem.getProductQuantity());
        if (ProductType.SINGPRODUCT.getCode().equals(orderItem.getProductType())) {
            if (WarehouseTypeEnum.BONDED.getCode().equals(orderItem.getWarehouseType())) {
                shopBondedWarehouseService.addSale(orderItem.getProductWarehouseId(), -orderItem.getProductQuantity());
            } else if (WarehouseTypeEnum.DOMESTIC.getCode().equals(orderItem.getWarehouseType())) {
                shopDomesticWarehouseService.addSale(orderItem.getProductWarehouseId(), -orderItem.getProductQuantity());
            } else {
                shopOverseasWarehouseService.addSale(orderItem.getProductWarehouseId(), -orderItem.getProductQuantity());
            }
        }
    }

    public void productSalesVolumeUp(ShopPortionReturnProduct shopPortionReturnProduct,ShopOrderItem orderItem) {
        long refundQty= -shopPortionReturnProduct.getProductCount();
        shopProductService.addSale(shopPortionReturnProduct.getProductId(),refundQty);
        if (ProductType.SINGPRODUCT.getCode().equals(orderItem.getProductType())) {
            if (WarehouseTypeEnum.BONDED.getCode().equals(orderItem.getWarehouseType())) {
                shopBondedWarehouseService.addSale(orderItem.getProductWarehouseId(),refundQty);
            } else if (WarehouseTypeEnum.DOMESTIC.getCode().equals(orderItem.getWarehouseType())) {
                shopDomesticWarehouseService.addSale(orderItem.getProductWarehouseId(), refundQty);
            } else {
                shopOverseasWarehouseService.addSale(orderItem.getProductWarehouseId(), refundQty);
            }
        }
    }
//    private List<ShopPortionReturnProduct> getRefundItemListByOverseas(ShopOrderReturnApply shopOrderReturnApply, List<ShopPortionReturnProduct> returnProductList) {
//        List<ErpTakeDeliveryItem> erpTakeDeliveryItemList = shopTakeDeliveryItemService.getStockOutList(shopOrderReturnApply.getOrderId());
//        List<ShopPortionReturnProduct> returnProductListNew = new ArrayList<>();
//        for (ShopPortionReturnProduct shopPortionReturnProduct : returnProductList) {
//            boolean isAllOut = false;
//            for (ErpTakeDeliveryItem erpTakeDeliveryItem : erpTakeDeliveryItemList) {
//                if (erpTakeDeliveryItem.getOrderItemId().equals(shopPortionReturnProduct.getShopItemId())) {
//                    if (erpTakeDeliveryItem.getTotalCount() == shopPortionReturnProduct.getProductCount().intValue()) {
//                        isAllOut = true;
//                    } else {
//                        shopPortionReturnProduct.setProductCount(shopPortionReturnProduct.getProductCount() - erpTakeDeliveryItem.getTotalCount());
//                    }
//                }
//            }
//            if (!isAllOut) {
//                returnProductListNew.add(shopPortionReturnProduct);
//            }
//        }
//        return returnProductListNew;
//    }
}
