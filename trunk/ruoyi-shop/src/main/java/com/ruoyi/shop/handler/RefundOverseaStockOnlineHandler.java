package com.ruoyi.shop.handler;

import com.ruoyi.common.annotation.DLock;
import com.ruoyi.erp.common.constant.CacheKeyConstant;
import com.ruoyi.erp.common.enums.*;
import com.ruoyi.model.domain.ErpWarehouseProducts;
import com.ruoyi.erp.handler.InventoryHandler;
import com.ruoyi.erp.handler.SubInventoryHandler;
import com.ruoyi.model.SubInventorModel;
import com.ruoyi.erp.service.IErpWarehouseProductsService;
import com.ruoyi.erp.tools.RfidStatusLogTools;
import com.ruoyi.shop.common.enums.OrderWarehoustProductRefundTypeEnum;
import com.ruoyi.shop.common.enums.ProductType;
import com.ruoyi.shop.common.enums.WarehouseTypeEnum;
import com.ruoyi.shop.domain.*;
import com.ruoyi.shop.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component
public class RefundOverseaStockOnlineHandler extends Handler {
//    private final IShopTakeDeliveryItemService shopTakeDeliveryItemService;
    private final IShopOrderWarehouseProductsService shopOrderWarehouseProductsService;
    private final IErpWarehouseProductsService erpWarehouseProductsService;
    private final IShopProductService shopProductService;
    private final IShopBondedWarehouseService shopBondedWarehouseService;
    private final IShopDomesticWarehouseService shopDomesticWarehouseService;
    private final IShopOverseasWarehouseService shopOverseasWarehouseService;
    private final RfidStatusLogTools rfidStatusLogTools;
    private final SubInventoryHandler subInventoryHandler;
    private final InventoryHandler inventoryHandler;
    @DLock(key = CacheKeyConstant.STOCK_LOCK)
    @Transactional(rollbackFor = RuntimeException.class)
    public synchronized void handleOrderReturnInventory(List<ShopOrderItem> orderItemList,  ShopOrderReturnApply shopOrderReturnApply,
                                                        List<ShopPortionReturnProduct> shopPortionReturnProductList) {
        int outQty;
        ShopOrderItem shopOrderItem;
        for (ShopPortionReturnProduct shopPortionReturnProduct : shopPortionReturnProductList) {
            //更新rfid商品相关数据
            outQty = 0;
            Map<String, SubInventorModel> oSubWarehouses = this.updateRfidProduct(shopPortionReturnProduct);
            if (oSubWarehouses.size() > 0) {
                SubInventorModel subInventorModel;
                for (Map.Entry<String, SubInventorModel> oitem : oSubWarehouses.entrySet()) {
                    subInventorModel = oitem.getValue();
                    subInventoryHandler.updateSubInventoryAndCreateHistory (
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
                    outQty += subInventorModel.getQty().intValue();
                }
            }
            shopOrderItem= getShopOrderItem(orderItemList,shopPortionReturnProduct.getShopItemId());
            if(shopOrderItem==null){
                throw new RuntimeException("对不起，系统错误！");
            }
            inventoryHandler.updateInventoryAndCreateHistory(shopOrderItem.getWarehouseId(),
                    shopPortionReturnProduct.getProductId(), shopOrderItem.getProductSkuId(), SourceTypeEnums.cancelOrder.getCode(),
                    shopPortionReturnProduct.getOrderId(), "", shopPortionReturnProduct.getErpUnitId(), shopOrderItem.getProductType(),
                    outQty, -outQty, 0);
            //更新销量
            this.productSalesVolumeUp(shopPortionReturnProduct,shopOrderItem);
        }
    }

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

        List<ShopOrderWarehouseProducts> shopOrderWarehouseProductsList;
        ShopOrderWarehouseProducts shopOrderWarehouseProducts;
        shopOrderWarehouseProductsList= shopOrderWarehouseProductsService.getListByOrderItemIdAndStatus(shopPortionReturnProduct.getShopItemId(), WarehouseProductsStatusEnum.TO_OUT.getCode());

        if (shopOrderWarehouseProductsList == null || shopOrderWarehouseProductsList.isEmpty()) {
            return map;
        }
        String SubWarehouseKey;
        String orderID=shopPortionReturnProduct.getOrderId().toString();
        SubInventorModel subInventorModel;
        List<ErpWarehouseProducts> erpWarehouseProductsList=new ArrayList<>();

//        if (shopOrderWarehouseProductsList == null || shopOrderWarehouseProductsList.isEmpty() ) {
//            throw new RuntimeException("RFID数据异常，退货时找不到对应的RFID进行操作。");
//        }
        for (int i = 0; i < shopPortionReturnProduct.getProductCount(); i++) {
            shopOrderWarehouseProducts = shopOrderWarehouseProductsList.get(i);
            shopOrderWarehouseProducts.setIsRefund(OrderWarehoustProductRefundTypeEnum.Y.getCode());
            ErpWarehouseProducts erpWarehouseProducts = erpWarehouseProductsService.getById(shopOrderWarehouseProducts.getWarehouseProductsId());
            Long logId = this.rfidStatusLogTools.save(erpWarehouseProducts, "销售退货回滚状态(原)", RfidStatusLogOperateTypeEnum.SALE.getCode(), orderID);

            updateRfidStatus(erpWarehouseProducts);
            erpWarehouseProducts.setLiquidationStatus(WarehouseProductsLiquidationStatusEnum.PENDING.getCode());
            erpWarehouseProducts.setUpdateTime(new Date());
            erpWarehouseProducts.setSalesTime(null);
            //更新rfid表和删除订单商品表的关联表数据
            erpWarehouseProductsList.add(erpWarehouseProducts);

            this.rfidStatusLogTools.save(erpWarehouseProducts, "销售退货回滚状态(新)", RfidStatusLogOperateTypeEnum.SALE.getCode(), orderID, logId);
//            shopPortionReturnProductRfidService.saveByRfid(shopOrderItem.getPortionReturnProductId(), erpWarehouseProducts.getRfid());
            SubWarehouseKey = erpWarehouseProducts.getSubwarehouseKey();
            subInventorModel = map.get(SubWarehouseKey);
            if (subInventorModel == null) {
                subInventorModel = new SubInventorModel(erpWarehouseProducts.getWarehouseId(), erpWarehouseProducts.getWarehouseSubId(),
                        erpWarehouseProducts.getProductId(), erpWarehouseProducts.getSkuStockId(), 1L, erpWarehouseProducts.getUnitId(), erpWarehouseProducts.getProductType());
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
        int warehouseProductType=erpWarehouseProducts.getWarehouseProductType();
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



    public void productSalesVolumeUp(ShopPortionReturnProduct shopPortionReturnProduct,ShopOrderItem shopOrderItem) {
        long refundQty = shopPortionReturnProduct.getProductCount();
        shopProductService.addSale(shopPortionReturnProduct.getProductId(), -refundQty);
        if (ProductType.SINGPRODUCT.getCode().equals(shopOrderItem.getProductType())) {
            if (WarehouseTypeEnum.BONDED.getCode().equals(shopOrderItem.getWarehouseType())) {
                shopBondedWarehouseService.addSale(shopOrderItem.getProductWarehouseId(), -refundQty);
            } else if (WarehouseTypeEnum.DOMESTIC.getCode().equals(shopOrderItem.getWarehouseType())) {
                shopDomesticWarehouseService.addSale(shopOrderItem.getProductWarehouseId(), -refundQty);
            } else {
                shopOverseasWarehouseService.addSale(shopOrderItem.getProductWarehouseId(), -refundQty);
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
