package com.ruoyi.shop.handler;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.DLock;
import com.ruoyi.erp.common.constant.CacheKeyConstant;
import com.ruoyi.erp.common.enums.*;
import com.ruoyi.model.ShopOrderDeliveryItemModel;
import com.ruoyi.model.domain.ErpStockOut;
import com.ruoyi.model.domain.ErpTakeDeliveryItem;
import com.ruoyi.model.domain.ErpWarehouse;
import com.ruoyi.model.domain.ErpWarehouseProducts;
import com.ruoyi.erp.handler.InventoryHandler;
import com.ruoyi.erp.handler.SubInventoryHandler;
import com.ruoyi.erp.mapper.ErpStockOutDetailMapper;
import com.ruoyi.erp.mapper.ErpStockOutMapper;
import com.ruoyi.model.StockOutDetailModel;
import com.ruoyi.model.SubInventorModel;
import com.ruoyi.erp.service.IErpStockOutService;
import com.ruoyi.erp.service.IErpWarehouseProductsService;
import com.ruoyi.erp.service.IErpWarehouseService;
import com.ruoyi.erp.service.IShopTakeDeliveryItemService;
import com.ruoyi.erp.tools.RfidStatusLogTools;
import com.ruoyi.shop.common.enums.WarehouseTypeEnum;
import com.ruoyi.shop.common.enums.*;
import com.ruoyi.shop.domain.*;
import com.ruoyi.shop.model.refund.GoodsDetailModel;
import com.ruoyi.shop.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.*;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component
public class RefundInventoryHandler extends Handler {
    private final ErpStockOutDetailMapper erpStockOutDetailMapper;
    private final ErpStockOutMapper erpStockOutMapper;

    private final IErpWarehouseService erpWarehouseService;
    //    private final IErpInventoryService erpInventoryService;
//    private final IErpInventoryHistoryService erpInventoryHistoryService;
//    private final IShopActivitySkuService shopActivitySkuService;
//    private final IShopActivityService shopActivityService;
//    private final IShopSeckillActivityTimeSkuService shopSeckillActivityTimeSkuService;
//    private final IShopSecondkillActivityTimeService shopSecondkillActivityTimeService;
    private final IShopOrderReturnApplyService shopOrderReturnApplyService;
    private final IShopPortionReturnProductService shopPortionReturnProductService;
    //    private final IShopOrderItemService orderItemService;
    private final IShopTakeDeliveryItemService shopTakeDeliveryItemService;
    //    private final IShopOrderDeliveryItemService shopOrderDeliveryItemService;
    private final IShopOrderService shopOrderService;
    private final IShopOrderWarehouseProductsService shopOrderWarehouseProductsService;
    private final IErpWarehouseProductsService erpWarehouseProductsService;
    //    private final IShopSeckillSkuWarehouseProductsService shopSeckillSkuWarehouseProductsService;
//    private final IShopActivitySkuWarehouseProductsService shopActivitySkuWarehouseProductsService;
    private final IShopPortionReturnProductRfidService shopPortionReturnProductRfidService;
    private final IShopProductService shopProductService;
    private final IShopBondedWarehouseService shopBondedWarehouseService;
    private final IShopDomesticWarehouseService shopDomesticWarehouseService;
    private final IShopOverseasWarehouseService shopOverseasWarehouseService;
    @Qualifier("erpStockOutService")
    private final IErpStockOutService erpStockOutService;
    //    @Qualifier("erpTakeSelfStockOutService")
//    private final IErpStockOutService erpTakeSelfStockOutService;
    private final RfidStatusLogTools rfidStatusLogTools;
    private final SubInventoryHandler subInventoryHandler;
    private final InventoryHandler inventoryHandler;

//    private final ShopOrderDeliveryItemMapper shopOrderDeliveryItemMapper;

    @DLock(key = CacheKeyConstant.STOCK_LOCK)
    public synchronized void handle(List<ShopOrderItem> orderItemList, ShopOrderReturnApply shopOrderReturnApply) {
        // 回退流水
        this.handleOrderReturnInventory(orderItemList, null, shopOrderReturnApply);

        // 更新退货单为待退款
        this.checkStatus(shopOrderReturnApply, shopOrderService.getById(shopOrderReturnApply.getOrderId()));

    }

    @DLock(key = CacheKeyConstant.STOCK_LOCK)
    public synchronized void handle(List<ShopOrderItem> orderItemList, List<GoodsDetailModel> productList, ShopOrderReturnApply shopOrderReturnApply) {
        // 回退流水
        this.handleOrderReturnInventory(orderItemList, productList, shopOrderReturnApply);

        // 更新退货单为待退款
        this.checkStatus(shopOrderReturnApply, shopOrderService.getById(shopOrderReturnApply.getOrderId()));
    }

//    public synchronized void handle(ShopOrder order, ShopOrderReturnApply shopOrderReturnApply) {
//        // 回退流水
//        this.handleOrderReturnInventory(order, shopOrderReturnApply);
//
//        // 更新退货单为待退款
//        this.checkStatus(shopOrderReturnApply,order);
//    }
//
//    private void handleOrderReturnInventory(ShopOrder order, ShopOrderReturnApply shopOrderReturnApply) {
//        List<ShopOrderItem> orderItemList = this.orderItemService.getOrderItemListByOrderId(order.getId());
//        List<ShopPortionReturnProduct> returnProductList = this.shopPortionReturnProductService.list(new LambdaQueryWrapper<ShopPortionReturnProduct>().eq(ShopPortionReturnProduct::getReturnApplyId, shopOrderReturnApply.getId()));
//        List<ShopOrderItem> needReturnItemList = this.getNeedReturnItemList(orderItemList, returnProductList);
//
//        for (ShopOrderItem orderItem : needReturnItemList) {
//
//            if (orderItem.getActivityType() == ActivityType.COMMON.getCode().intValue()) { // 普通商品
//
//                ErpInventory erpInventory = this.erpInventoryService.getInventory(shopOrderReturnApply.getWarehouseId(), orderItem.getProductId(), orderItem.getProductSkuId()).get(0);
//                erpInventoryHistory.setBeforeQuantity(erpInventory.getStockQuantity());                 // 变动前数量
//                erpInventoryHistory.setChangeQuantity(orderItem.getProductQuantity().intValue());       // 变动数量
//                erpInventoryHistory.setAfterQuantity(erpInventory.getStockQuantity() + orderItem.getProductQuantity().intValue());      // 变动后数量
//
//                erpInventoryHistory.setLockBeforeQuantity(erpInventory.getLockQuantity());              // 冻结变动前数量
//                erpInventoryHistory.setLockChangeQuantity(orderItem.getProductQuantity().intValue());   // 冻结变动数量
//                erpInventoryHistory.setLockAfterQuantity(erpInventory.getLockQuantity() - orderItem.getProductQuantity().intValue());   // 冻结变动后数量
//
//                erpInventoryHistory.setUnitId(erpInventory.getUnitId());
//
//                erpInventory.setStockQuantity(erpInventory.getStockQuantity() + orderItem.getProductQuantity().intValue());
//                erpInventory.setLockQuantity(erpInventory.getLockQuantity() - orderItem.getProductQuantity().intValue());
//                erpInventoryService.updateById(erpInventory);
//
//            } else if (orderItem.getActivityType() == ActivityType.ACTIVITY.getCode().intValue()) { // 活动商品
//
//                ShopActivitySku shopActivitySku = this.shopActivitySkuService.getById(orderItem.getId());
//                erpInventoryHistory.setBeforeQuantity(shopActivitySku.getCount());
//                erpInventoryHistory.setChangeQuantity(orderItem.getProductQuantity().intValue());
//                erpInventoryHistory.setAfterQuantity(shopActivitySku.getCount() + orderItem.getProductQuantity().intValue());
//
//                shopActivitySku.setCount(shopActivitySku.getCount() + orderItem.getProductQuantity().intValue());
//                this.shopActivitySkuService.updateById(shopActivitySku);
//
//            } else { // 秒杀商品
//
//                ShopSeckillActivityTimeSku shopSeckillActivityTimeSku = this.shopSeckillActivityTimeSkuService.getById(orderItem.getId());
//                erpInventoryHistory.setBeforeQuantity(shopSeckillActivityTimeSku.getCount());
//                erpInventoryHistory.setChangeQuantity(orderItem.getProductQuantity().intValue());
//                erpInventoryHistory.setAfterQuantity(shopSeckillActivityTimeSku.getCount() + orderItem.getProductQuantity().intValue());
//
//                shopSeckillActivityTimeSku.setCount(shopSeckillActivityTimeSku.getCount() + orderItem.getProductQuantity().intValue());
//                shopSeckillActivityTimeSkuService.updateById(shopSeckillActivityTimeSku);
//            }
//
//            erpInventoryHistoryService.save(erpInventoryHistory);
//        }
//    }

//    private ErpInventoryHistory setPublicErpInventoryHistory(ShopOrderItem orderItem, ShopOrderReturnApply shopOrderReturnApply) {
//        ErpInventoryHistory erpInventoryHistory = new ErpInventoryHistory();
//        erpInventoryHistory.setWarehouseId(shopOrderReturnApply.getWarehouseId());
//        erpInventoryHistory.setProductId(orderItem.getProductId());
//        erpInventoryHistory.setSkuStockId(orderItem.getProductSkuId());
//        erpInventoryHistory.setSourceType(SourceTypeEnums.cancelOrder.getCode());
//        erpInventoryHistory.setSourceId(orderItem.getOrderId());
//        erpInventoryHistory.setCreateTime(new Date());
//        return erpInventoryHistory;
//    }


//    private void handleOrderReturnInventory(List<ShopOrderItem> orderItemList, List<GoodsDetailModel> productList, ShopOrderReturnApply shopOrderReturnApply) {
//
//        ErpWarehouse warehouse = erpWarehouseService.getById(shopOrderReturnApply.getWarehouseId());
//        List<ShopPortionReturnProduct> returnProductList = shopPortionReturnProductService.list(new LambdaQueryWrapper<ShopPortionReturnProduct>().eq(ShopPortionReturnProduct::getReturnApplyId, shopOrderReturnApply.getId()));
//
//        if(WarehouseTypeEnum.OVERSEAS.getCode().equals(warehouse.getType())){
//            returnProductList = getRefundItemListByOverseas(shopOrderReturnApply,returnProductList);
//        }
//
//        List<ShopOrderItem> needReturnItemList;
//        if (productList != null && productList.size() > 0) {
//            needReturnItemList = getOrderItems(orderItemList, productList,returnProductList);
//        } else {
//            needReturnItemList = getNeedReturnItemList(orderItemList, returnProductList);
//        }
//
//        Map<Long, ShopOrderItem> commonMap = new HashMap<>(orderItemList.size());
//        Map<Long, ShopOrderItem> activityMap = new HashMap<>(orderItemList.size());
//        Map<Long, ShopOrderItem> seckillMap = new HashMap<>(orderItemList.size());
//        for (ShopOrderItem shopOrderItem : needReturnItemList) {
//            //1、普通商品
//            if (shopOrderItem.getActivityType().equals(ActivityType.COMMON.getCode())) {
//                ErpInventory erpInventory = this.erpInventoryService.getInventory(warehouse.getId(),
//                        shopOrderItem.getProductId(), shopOrderItem.getProductSkuId()).get(0);
//                commonMap.put(erpInventory.getId(), shopOrderItem);
//            }
//
//            //2、精选活动商品
//            if (shopOrderItem.getActivityType().equals(ActivityType.ACTIVITY.getCode())) {
//                ShopActivitySku shopActivitySku = shopActivitySkuService.getByAcProductId(shopOrderItem.getActivityProductId(), null, shopOrderItem.getProductSkuId());
//                activityMap.put(shopActivitySku.getId(), shopOrderItem);
//            }
//
//            //3、秒杀商品
//            if (shopOrderItem.getActivityType().equals(ActivityType.SECKILL.getCode())) {
//                ShopSeckillActivityTimeSku shopSeckillActivityTimeSku = shopSeckillActivityTimeSkuService.getByAcProductId(shopOrderItem.getSeckillProductId(), null, shopOrderItem.getProductSkuId());
//                seckillMap.put(shopSeckillActivityTimeSku.getId(), shopOrderItem);
//            }
//
//            //更新销量
//            this.productSalesVolumeUp(shopOrderItem);
//        }
//        //取消订单 回退库存，并生成流水
//        if (!commonMap.isEmpty()) {
//            for (Long id : commonMap.keySet()) {
//                ShopOrderItem shopOrderItem = commonMap.get(id);
//                ErpInventory erpInventory = erpInventoryService.getById(id);
//                ErpInventoryHistory erpInventoryHistory = new ErpInventoryHistory();
//                erpInventoryHistory.setWarehouseId(erpInventory.getWarehouseId());
//                erpInventoryHistory.setProductId(shopOrderItem.getProductId());
//                erpInventoryHistory.setSkuStockId(shopOrderItem.getProductSkuId());
//                erpInventoryHistory.setSourceType(SourceTypeEnums.cancelOrder.getCode());
//                erpInventoryHistory.setSourceId(shopOrderItem.getOrderId());
//                erpInventoryHistory.setCreateTime(new Date());
//
//                //变动前数量
//                erpInventoryHistory.setBeforeQuantity(erpInventory.getStockQuantity());
//                //变动数量
//                erpInventoryHistory.setChangeQuantity(shopOrderItem.getProductQuantity().intValue());
//                //冻结变动前数量
//                erpInventoryHistory.setLockBeforeQuantity(erpInventory.getLockQuantity());
//                //冻结变动数量
//                erpInventoryHistory.setLockChangeQuantity(-shopOrderItem.getProductQuantity().intValue());
//                //变动后数量
//                erpInventoryHistory.setAfterQuantity(erpInventory.getStockQuantity() + shopOrderItem.getProductQuantity().intValue());
//                //冻结变动后数量
//                erpInventoryHistory.setLockAfterQuantity(erpInventory.getLockQuantity() - shopOrderItem.getProductQuantity().intValue());
//                erpInventoryHistory.setUnitId(erpInventory.getUnitId());
//
//
//                erpInventory.setStockQuantity(erpInventory.getStockQuantity() + shopOrderItem.getProductQuantity().intValue());
//                erpInventory.setLockQuantity(erpInventory.getLockQuantity() - shopOrderItem.getProductQuantity().intValue());
//
//                erpInventoryHistoryService.save(erpInventoryHistory);
//                erpInventoryService.updateById(erpInventory);
//
//
//                //子库存流水
//                Map<String, FreezeReplaceModel> returnSubMap = new HashMap<>();
//                refundProductStockRecord(returnSubMap, shopOrderItem);
//                for (String key : __REDACTED_SECRET__)){
//                    FreezeReplaceModel model = returnSubMap.get(key);
//                    subInventoryHandler.updateSubInventoryAndCreateHistory(shopOrderItem.getWarehouseId(),
//                            model.getSubWarehouseId(), model.getProductId(), model.getSkuStockId(), SourceTypeEnums.cancelOrder.getCode(),
//                            shopOrderItem.getOrderId(), "", model.getUnitId(), model.getProductType(), model.getStockQuantity(), model.getLockQuantity(), null);
//                }
//
//                //更新rfid商品相关数据
//                this.updateRfidProduct(shopOrderItem,null,null);
//            }
//        }
//
//        //精选活动商品 回退库存，并生成流水
//        if (!activityMap.isEmpty()) {
//            for (Long id : activityMap.keySet()) {
//                ShopOrderItem shopOrderItem = activityMap.get(id);
//                ShopActivitySku shopActivitySku = shopActivitySkuService.getById(id);
//                shopActivitySku.setSurplusStock(shopActivitySku.getSurplusStock() + shopOrderItem.getProductQuantity().intValue());
//
////                erpInventoryHistoryService.save(erpInventoryHistory);
//                shopActivitySkuService.updateById(shopActivitySku);
//                ShopActivity shopActivity = shopActivityService.getBySkuId(shopActivitySku.getId());
//                if(ShopActivityStatusEnums.THE_END.getCode().equals(shopActivity.getStatus())){
////                    ShopTakeDeliveryItem shopTakeDeliveryItem = shopTakeDeliveryItemService.getSuccessItemByItemId(shopOrderItem.getOrderId(),shopOrderItem.getId());
////                    if(shopTakeDeliveryItem != null){
//                        ErpInventory erpInventory = erpInventoryService.getInventory(shopOrderItem.getWarehouseId(),shopOrderItem.getProductId(),shopActivitySku.getSkuStockId()).get(0);
//
//                        ErpInventoryHistory erpInventoryHistory = new ErpInventoryHistory();
//                        erpInventoryHistory.setWarehouseId(warehouse.getId());
//                        erpInventoryHistory.setProductId(shopOrderItem.getProductId());
//                        erpInventoryHistory.setSkuStockId(shopOrderItem.getProductSkuId());
//                        erpInventoryHistory.setSourceType(SourceTypeEnums.cancelOrder.getCode());
//                        erpInventoryHistory.setSourceId(shopOrderItem.getOrderId());
//
//                        erpInventoryHistory.setBeforeQuantity(erpInventory.getStockQuantity());
//                        erpInventoryHistory.setChangeQuantity(shopOrderItem.getProductQuantity().intValue());
//                        erpInventoryHistory.setAfterQuantity(erpInventory.getStockQuantity() + shopOrderItem.getProductQuantity().intValue());
//                        erpInventoryHistory.setCreateTime(new Date());
//                        erpInventoryHistory.setUnitId(erpInventory.getUnitId());
//                        erpInventoryHistoryService.save(erpInventoryHistory);
//                        erpInventory.setStockQuantity(erpInventory.getStockQuantity() + shopOrderItem.getProductQuantity().intValue());
//                        erpInventory.setLockQuantity(erpInventory.getLockQuantity() - shopOrderItem.getProductQuantity().intValue());
//                        erpInventoryService.updateById(erpInventory);
////                    }
//                    //子库存流水
//                    Map<String, FreezeReplaceModel> returnSubMap = new HashMap<>();
//                    refundProductStockRecord(returnSubMap, shopOrderItem);
//                    for (String key : __REDACTED_SECRET__)){
//                        FreezeReplaceModel model = returnSubMap.get(key);
//                        subInventoryHandler.updateSubInventoryAndCreateHistory(shopOrderItem.getWarehouseId(),
//                                model.getSubWarehouseId(), model.getProductId(), model.getSkuStockId(), SourceTypeEnums.cancelOrder.getCode(),
//                                shopOrderItem.getOrderId(), "", model.getUnitId(), model.getProductType(), model.getStockQuantity(), model.getLockQuantity(), null);
//                    }
//                }
//                //更新rfid商品相关数据
//                this.updateRfidProduct(shopOrderItem,shopActivitySku.getId(),shopActivity.getStatus());
//            }
//        }
//
//        //秒杀商品 回退库存，并生成流水
//        if (!seckillMap.isEmpty()) {
//            for (Long id : seckillMap.keySet()) {
//                ShopOrderItem shopOrderItem = seckillMap.get(id);
//                ShopSeckillActivityTimeSku shopSeckillActivityTimeSku = shopSeckillActivityTimeSkuService.getById(id);
//
//                shopSeckillActivityTimeSku.setSurplusStock(shopSeckillActivityTimeSku.getSurplusStock() + shopOrderItem.getProductQuantity().intValue());
//
////                erpInventoryHistoryService.save(erpInventoryHistory);
//                shopSeckillActivityTimeSkuService.updateById(shopSeckillActivityTimeSku);
//                ShopSecondkillActivityTime shopSecondkillActivityTime = shopSecondkillActivityTimeService.getBySkuId(shopSeckillActivityTimeSku.getId());
//                if(SecondkillActivityTimeStatusEnums.THE_END.getCode().equals(shopSecondkillActivityTime.getStatus())){
////                    ShopTakeDeliveryItem shopTakeDeliveryItem = shopTakeDeliveryItemService.getSuccessItemByItemId(shopOrderItem.getOrderId(),shopOrderItem.getId());
////                    if(shopTakeDeliveryItem != null){
//                        ErpInventory erpInventory = erpInventoryService.getInventory(shopOrderItem.getWarehouseId(),shopOrderItem.getProductId(),shopSeckillActivityTimeSku.getSkuStockId()).get(0);
//
//                        ErpInventoryHistory erpInventoryHistory = new ErpInventoryHistory();
//                        erpInventoryHistory.setWarehouseId(warehouse.getId());
//                        erpInventoryHistory.setProductId(shopOrderItem.getProductId());
//                        erpInventoryHistory.setSkuStockId(shopOrderItem.getProductSkuId());
//                        erpInventoryHistory.setSourceType(SourceTypeEnums.cancelOrder.getCode());
//                        erpInventoryHistory.setSourceId(shopOrderItem.getOrderId());
//
//                        erpInventoryHistory.setBeforeQuantity(erpInventory.getStockQuantity());
//                        erpInventoryHistory.setChangeQuantity(shopOrderItem.getProductQuantity().intValue());
//                        erpInventoryHistory.setAfterQuantity(erpInventory.getStockQuantity() + shopOrderItem.getProductQuantity().intValue());
//                        erpInventoryHistory.setCreateTime(new Date());
//                        erpInventoryHistory.setUnitId(erpInventory.getUnitId());
//                        erpInventoryHistoryService.save(erpInventoryHistory);
//                        erpInventory.setStockQuantity(erpInventory.getStockQuantity() + shopOrderItem.getProductQuantity().intValue());
//                        erpInventory.setLockQuantity(erpInventory.getLockQuantity() - shopOrderItem.getProductQuantity().intValue());
//                        erpInventoryService.updateById(erpInventory);
////                    }
//                    //子库存流水
//                    Map<String, FreezeReplaceModel> returnSubMap = new HashMap<>();
//                    refundProductStockRecord(returnSubMap, shopOrderItem);
//                    for (String key : __REDACTED_SECRET__)){
//                        FreezeReplaceModel model = returnSubMap.get(key);
//                        subInventoryHandler.updateSubInventoryAndCreateHistory(shopOrderItem.getWarehouseId(),
//                                model.getSubWarehouseId(), model.getProductId(), model.getSkuStockId(), SourceTypeEnums.cancelOrder.getCode(),
//                                shopOrderItem.getOrderId(), "", model.getUnitId(), model.getProductType(), model.getStockQuantity(), model.getLockQuantity(), null);
//                    }
//                }
//                //更新rfid商品相关数据
//                this.updateRfidProduct(shopOrderItem,shopSeckillActivityTimeSku.getId(),shopSecondkillActivityTime.getStatus());
//            }
//        }
//    }


    private void handleOrderReturnInventory(List<ShopOrderItem> orderItemList, List<GoodsDetailModel> productList, ShopOrderReturnApply shopOrderReturnApply) {

        ErpWarehouse warehouse = erpWarehouseService.getById(shopOrderReturnApply.getWarehouseId());
        List<ShopPortionReturnProduct> returnProductList = shopPortionReturnProductService.list(new LambdaQueryWrapper<ShopPortionReturnProduct>().eq(ShopPortionReturnProduct::getReturnApplyId, shopOrderReturnApply.getId()));

        if (WarehouseTypeEnum.OVERSEAS.getCode().equals(warehouse.getType())) {
            returnProductList = getRefundItemListByOverseas(shopOrderReturnApply, returnProductList);
        }

        List<ShopOrderItem> needReturnItemList;
        if (productList != null && productList.size() > 0) {
            needReturnItemList = getOrderItems(orderItemList, productList, returnProductList);
        } else {
            needReturnItemList = getNeedReturnItemList(orderItemList, returnProductList);
        }

        int OutQty;

        for (ShopOrderItem shopOrderItem : needReturnItemList) {
//            Map<String, FreezeReplaceModel> returnSubMap = new HashMap<>();
            //更新rfid商品相关数据
            OutQty = 0;
            Map<String, SubInventorModel> oSubWarehouses = this.updateRfidProduct(shopOrderItem);
            if (oSubWarehouses.size() > 0) {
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
            }
            //1、普通商品
//            if (shopOrderItem.getActivityType().equals(ActivityType.COMMON.getCode())) {
//                inventoryHandler.updateInventoryAndCreateHistory(shopOrderItem.getWarehouseId(),
//                        shopOrderItem.getProductId(),shopOrderItem.getProductSkuId(),SourceTypeEnums.cancelOrder.getCode(),
//                        shopOrderItem.getOrderId(),"",shopOrderItem.getErpUnitId(),shopOrderItem.getProductType(),
//                        OutQty,-OutQty,0);
//                //子库存流水
////                refundProductStockRecord(returnSubMap, shopOrderItem);
////                for (String key : __REDACTED_SECRET__)){
////                    FreezeReplaceModel model = returnSubMap.get(key);
////                    subInventoryHandler.updateSubInventoryAndCreateHistory(shopOrderItem.getWarehouseId(),
////                            model.getSubWarehouseId(), model.getProductId(), model.getSkuStockId(), SourceTypeEnums.cancelOrder.getCode(),
////                            shopOrderItem.getOrderId(), "", model.getUnitId(), model.getProductType(), model.getStockQuantity(), model.getLockQuantity(), null);
////                }
//            }

            //2、精选活动商品
//            if (shopOrderItem.getActivityType().equals(ActivityType.ACTIVITY.getCode())) {
//
////                ShopActivitySku shopActivitySku = shopActivitySkuService.getById(shopOrderItem.getProductId());
//                ShopActivitySku shopActivitySku =  shopActivitySkuService.getByAcProductId(shopOrderItem.getActivityProductId(), null, shopOrderItem.getProductSkuId());
//
//          //      shopActivitySku.setSurplusStock(shopActivitySku.getSurplusStock() + shopOrderItem.getProductQuantity().intValue());
//                shopActivitySkuService.updateById(shopActivitySku);
////                ShopActivity shopActivity = shopActivityService.getBySkuId(shopActivitySku.getId());
////                inventoryHandler.updateInventoryAndCreateHistory(shopOrderItem.getWarehouseId(),
////                            shopOrderItem.getProductId(),shopOrderItem.getProductSkuId(),SourceTypeEnums.cancelOrder.getCode(),
////                            shopOrderItem.getOrderId(),"",shopOrderItem.getErpUnitId(),shopOrderItem.getProductType(),
////                            shopOrderItem.getProductQuantity().intValue(),-shopOrderItem.getProductQuantity().intValue(),0);
//
//            }
//
//            //3、秒杀商品
//            if (shopOrderItem.getActivityType().equals(ActivityType.SECKILL.getCode())) {
//                ShopSeckillActivityTimeSku shopSeckillActivityTimeSku = shopSeckillActivityTimeSkuService.getById(shopOrderItem.getProductId());
//           //     shopSeckillActivityTimeSku.setSurplusStock(shopSeckillActivityTimeSku.getSurplusStock() + shopOrderItem.getProductQuantity().intValue());
//                shopSeckillActivityTimeSkuService.updateById(shopSeckillActivityTimeSku);
////                ShopSecondkillActivityTime shopSecondkillActivityTime = shopSecondkillActivityTimeService.getBySkuId(shopSeckillActivityTimeSku.getId());
//
////                inventoryHandler.updateInventoryAndCreateHistory(shopOrderItem.getWarehouseId(),
////                            shopOrderItem.getProductId(),shopOrderItem.getProductSkuId(),SourceTypeEnums.cancelOrder.getCode(),
////                            shopOrderItem.getOrderId(),"",shopOrderItem.getErpUnitId(),shopOrderItem.getProductType(),
////                            shopOrderItem.getProductQuantity().intValue(),-shopOrderItem.getProductQuantity().intValue(),0);
//
//            }
            inventoryHandler.updateInventoryAndCreateHistory(shopOrderItem.getWarehouseId(),
                    shopOrderItem.getProductId(), shopOrderItem.getProductSkuId(), SourceTypeEnums.cancelOrder.getCode(),
                    shopOrderItem.getOrderId(), "", shopOrderItem.getErpUnitId(), shopOrderItem.getProductType(),
                    OutQty, -OutQty, 0);
            //更新销量
            this.productSalesVolumeUp(shopOrderItem);
        }
    }

    //统计不同子仓库不同商品
//    private void refundProductStockRecord(Map<String, FreezeReplaceModel> refundMap, ShopOrderItem shopOrderItem){
//
//        List<ErpWarehouseProducts> rfidList = erpWarehouseProductsService.getListByOrderItemId(shopOrderItem.getOrderId(), shopOrderItem.getId());
//        for (ErpWarehouseProducts rfid : rfidList) {
//            String modelKey = __REDACTED_SECRET__).toString() + rfid.getProductId() + rfid.getSkuStockId();
//            FreezeReplaceModel model = refundMap.get(modelKey);
//            if (model != null) {
//                model.setLockQuantity(model.getLockQuantity() - 1);
//                model.setStockQuantity(model.getStockQuantity() + 1);
//            } else {
//                model = new FreezeReplaceModel();
//                model.setProductId(rfid.getProductId());
//                model.setSubWarehouseId(rfid.getWarehouseSubId());
//                model.setSkuStockId(rfid.getSkuStockId());
//                model.setUnitId(rfid.getUnitId());
//                model.setProductType(rfid.getProductType());
//                model.setLockQuantity(-1);
//                model.setStockQuantity(1);
//                refundMap.put(modelKey, model);
//            }
//        }
//
//    }


    private void checkStatus(ShopOrderReturnApply shopOrderReturnApply, ShopOrder order) {

        //判断有没有已审批的出仓单，如果存在则取消该出仓单
        if (WarehouseTypeEnum.OVERSEAS.getCode().equals(order.getWarehouseType()) &&
                order.getSourceType() != SourceTypeEnum.OFFLINE.getCode().intValue()) {
//            List<ErpStockOut> erpStockOutList = erpTakeSelfStockOutService.getBytakeOrderId(order.getId(), StockOutStatusEnum.APPROVED.getCode());
//            for(ErpStockOut erpStockOut:erpStockOutList){
//                erpStockOut.setStatus(com.ruoyi.erp.common.enums.StockOutStatusEnum.CANCELLED.getCode());
//                erpTakeSelfStockOutService.updateById(erpStockOut);
//            }
        } else {
            long DeliveryID = -1;
            List<ErpStockOut> listStockOut = erpStockOutService.getListByDeliveryOutBillNumber(shopOrderReturnApply.getOrderSn(), null);
            for (ErpStockOut erpStockOut : listStockOut) {
                if (erpStockOut.getStatus() == StockOutStatusEnum.APPROVED.getCode()) {
                    erpStockOut.setStatus(com.ruoyi.erp.common.enums.StockOutStatusEnum.CANCELLED.getCode());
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
                    erpStockOut.setStatus(com.ruoyi.erp.common.enums.StockOutStatusEnum.CANCELLED.getCode());
                    erpStockOutService.updateById(erpStockOut);
                }
                DeliveryID = erpStockOut.getOrderDeliveryId();
            }
            if (DeliveryID > 0) {
                if (erpStockOutMapper.getOutedProductCount(DeliveryID) > 0) {
                    shopOrderReturnApply.setStatus(RefundStatusEnum.PRODUCT_RETURN.getCode());
                } else {
                    shopOrderReturnApply.setStatus(RefundStatusEnum.PENDING_REFUND.getCode());
                }
                shopOrderReturnApply.setHandleTime(new Date());
                shopOrderReturnApplyService.updateById(shopOrderReturnApply);
            }

        }


    }

    // 剔除未退款商品
    private List<ShopOrderItem> getOrderItems(List<ShopOrderItem> orderItemList, List<GoodsDetailModel> productList, List<ShopPortionReturnProduct> returnProductList) {
        List<ShopOrderItem> orderItems = new ArrayList<>();
        for (ShopOrderItem shopOrderItem : orderItemList) {
            for (ShopPortionReturnProduct returnProduct : returnProductList) {
                if (shopOrderItem.getId().equals(returnProduct.getShopItemId())) {
                    shopOrderItem.setPortionReturnProductId(returnProduct.getId());
                }
            }
            for (GoodsDetailModel productDetailModel : productList) {
                if (shopOrderItem.getId().equals(productDetailModel.getId())) {
                    if (productDetailModel.getCount() > 0) {
                        shopOrderItem.setProductQuantity(productDetailModel.getCount().longValue());
                        orderItems.add(shopOrderItem);
                    }
                }
            }
        }
        return orderItems;
    }

    private List<ShopOrderItem> getNeedReturnItemList(List<ShopOrderItem> orderItemList, List<ShopPortionReturnProduct> returnProductList) {
        List<ShopOrderItem> orderItems = new ArrayList<>();
        for (ShopOrderItem shopOrderItem : orderItemList) {
            for (ShopPortionReturnProduct returnProduct : returnProductList) {
                if (shopOrderItem.getId().equals(returnProduct.getShopItemId())) {
                    shopOrderItem.setProductQuantity(returnProduct.getProductCount());
                    shopOrderItem.setPortionReturnProductId(returnProduct.getId());
                    orderItems.add(shopOrderItem);
                }
            }
        }
        return orderItems;
    }

    /**
     * 处理rfid表数据
     */
    @DLock(key = CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE)
    public Map<String, SubInventorModel> updateRfidProduct(ShopOrderItem shopOrderItem) {
        //取出跟订单商品所有的rfid商品
        Map<String, SubInventorModel> map = new HashMap<>();

        List<ShopOrderWarehouseProducts> shopOrderWarehouseProductsList = shopOrderWarehouseProductsService.getListByOrderItemIdAndStatus(shopOrderItem.getId(), WarehouseProductsStatusEnum.TO_OUT.getCode());

        if (shopOrderWarehouseProductsList == null || shopOrderWarehouseProductsList.isEmpty()) {
            return map;
        }
//        int outedQty = 0;
//        ShopOrderDeliveryItemSendMailDomain outStockQty = shopOrderDeliveryItemMapper.getOutStockQty(shopOrderItem.getOrderId(), shopOrderItem.getProductId(), shopOrderItem.getProductSkuId());
//        int outedQty=outStockQty.getOutQty();
//        shopOrderItem.setProductSkuId(shopOrderItem.getProductSkuId() == null ? 0L : shopOrderItem.getProductSkuId() );
//        List<ShopOrderDeliveryItemSendMailDomain> deliveryItemList = shopOrderDeliveryItemService.getOrderItemByOrderId(shopOrderItem.getOrderId());
//        for (ShopOrderDeliveryItemSendMailDomain deliveryItem : deliveryItemList) {
//            deliveryItem.setProductSkuId(deliveryItem.getProductSkuId() == null ? 0L : deliveryItem.getProductSkuId() );
//            if (deliveryItem.getProductId().compareTo(shopOrderItem.getProductId()) == 0
//                && deliveryItem.getProductSkuId().compareTo(shopOrderItem.getProductSkuId()) == 0) {
//                outedQty += deliveryItem.getOutQty();
//            }
//        }


//        int outQty ;
//        if (activityStatus == null) {
//            shopOrderItem.setProductSkuId(shopOrderItem.getProductSkuId() == null ? 0L : shopOrderItem.getProductSkuId() );
//            List<ShopOrderDeliveryItemSendMailDomain> deliveryItemList = shopOrderDeliveryItemService.getOrderItemByOrderId(shopOrderItem.getOrderId());
//            for (ShopOrderDeliveryItemSendMailDomain deliveryItem : deliveryItemList) {
//                deliveryItem.setProductSkuId(deliveryItem.getProductSkuId() == null ? 0L : deliveryItem.getProductSkuId() );
//                if (deliveryItem.getProductId().compareTo(shopOrderItem.getProductId()) == 0
//                    && deliveryItem.getProductSkuId().compareTo(shopOrderItem.getProductSkuId()) == 0) {
//                    outQty = deliveryItem.getOutQty();
//                }
//            }
//
//        } else {

        String SubWarehouseKey;
        SubInventorModel subInventorModel;
        for (ShopOrderWarehouseProducts shopOrderWarehouseProducts : shopOrderWarehouseProductsList) {
            shopOrderWarehouseProducts.setIsRefund(OrderWarehoustProductRefundTypeEnum.Y.getCode());
            ErpWarehouseProducts erpWarehouseProducts = erpWarehouseProductsService.getById(shopOrderWarehouseProducts.getWarehouseProductsId());
            Long logId = this.rfidStatusLogTools.save(erpWarehouseProducts, "销售退货回滚状态(原)", RfidStatusLogOperateTypeEnum.SALE.getCode(), shopOrderItem.getOrderId().toString());
            //如果是活动商品则判断活动是否结束，如果结束则rfid商品变为待销售状态，未结束则变为已冻结状态
            if (!WarehouseProductTypeEnum.COMMON.getCode().equals(erpWarehouseProducts.getWarehouseProductType())) {
//                    erpWarehouseProducts.setStatus(WarehouseProductsStatusEnum.TO_SALE.getCode());
                erpWarehouseProducts.setWarehouseProductType(WarehouseProductTypeEnum.COMMON.getCode());
            }
            erpWarehouseProducts.setStatus(WarehouseProductsStatusEnum.TO_SALE.getCode());
            erpWarehouseProducts.setLiquidationStatus(WarehouseProductsLiquidationStatusEnum.PENDING.getCode());
            erpWarehouseProducts.setUpdateTime(new Date());
            erpWarehouseProducts.setSalesTime(null);
            //更新rfid表和删除订单商品表的关联表数据
            erpWarehouseProductsService.updateById(erpWarehouseProducts);
            this.rfidStatusLogTools.save(erpWarehouseProducts, "销售退货回滚状态(新)", RfidStatusLogOperateTypeEnum.SALE.getCode(), shopOrderItem.getOrderId().toString(), logId);
            shopOrderWarehouseProductsService.updateById(shopOrderWarehouseProducts);
            shopPortionReturnProductRfidService.saveByRfid(shopOrderItem.getPortionReturnProductId(), erpWarehouseProducts.getRfid());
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

        return map;
    }

//    public void productSalesVolumeUp(List<ShopOrderItem> shopOrderItemList) {
//        for (ShopOrderItem shopOrderItem : shopOrderItemList) {
//            productSalesVolumeUp(shopOrderItem);
//        }
//    }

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

    private List<ShopPortionReturnProduct> getRefundItemListByOverseas(ShopOrderReturnApply shopOrderReturnApply, List<ShopPortionReturnProduct> returnProductList) {
        List<ErpTakeDeliveryItem> erpTakeDeliveryItemList = shopTakeDeliveryItemService.getStockOutList(shopOrderReturnApply.getOrderId());
        List<ShopPortionReturnProduct> returnProductListNew = new ArrayList<>();
        for (ShopPortionReturnProduct shopPortionReturnProduct : returnProductList) {
            boolean isAllOut = false;
            for (ErpTakeDeliveryItem erpTakeDeliveryItem : erpTakeDeliveryItemList) {
                if (erpTakeDeliveryItem.getOrderItemId().equals(shopPortionReturnProduct.getShopItemId())) {
                    if (erpTakeDeliveryItem.getTotalCount() == shopPortionReturnProduct.getProductCount().intValue()) {
                        isAllOut = true;
                    } else {
                        shopPortionReturnProduct.setProductCount(shopPortionReturnProduct.getProductCount() - erpTakeDeliveryItem.getTotalCount());
                    }
                }
            }
            if (!isAllOut) {
                returnProductListNew.add(shopPortionReturnProduct);
            }
        }
        return returnProductListNew;
    }
}
