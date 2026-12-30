package com.ruoyi.shop.handler;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.DLock;
import com.ruoyi.common.enums.ShopActivityStatusEnums;
import com.ruoyi.erp.common.constant.CacheKeyConstant;
import com.ruoyi.erp.common.enums.RfidStatusLogOperateTypeEnum;
import com.ruoyi.erp.common.enums.SourceTypeEnums;
import com.ruoyi.erp.common.enums.WarehouseProductTypeEnum;
import com.ruoyi.erp.common.enums.WarehouseProductsStatusEnum;
import com.ruoyi.model.domain.*;
import com.ruoyi.erp.handler.InventoryHandler;
import com.ruoyi.erp.handler.SubInventoryHandler;
import com.ruoyi.model.SubInventorModel;
import com.ruoyi.erp.service.*;
import com.ruoyi.erp.tools.RfidStatusLogTools;
import com.ruoyi.model.domain.*;
import com.ruoyi.shop.common.enums.ActivityStatusEnum;
import com.ruoyi.shop.common.enums.ActivityType;
import com.ruoyi.shop.common.enums.OrderStatusEnum;
import com.ruoyi.shop.common.enums.WarehouseTypeEnum;
import com.ruoyi.shop.domain.*;
import com.ruoyi.shop.service.*;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component
public class CancelOrderHandler extends Handler {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

//    private final IShopOrderService shopOrderService;

    private final IShopOrderItemService shopOrderItemService;

//    private final IShopProductService shopProductService;
//
//    private final IShopBondedWarehouseService shopBondedWarehouseService;
//
//    private final IShopDomesticWarehouseService shopDomesticWarehouseService;
//
//    private final IShopOverseasWarehouseService shopOverseasWarehouseService;
//
//    private final IShopIntegrationChangeHistoryService shopIntegrationChangeHistoryService;
//
//    private final ISysConfigService sysConfigService;

    private final IErpAreaService erpAreaService;

    private final IErpWarehouseService erpWarehouseService;

    private final IErpInventoryService erpInventoryService;
//
//    private final IErpInventoryHistoryService erpInventoryHistoryService;

    private final IShopActivitySkuService shopActivitySkuService;

    private final IShopSeckillActivityTimeSkuService shopSeckillActivityTimeSkuService;

    private final IErpTakeAreaService erpTakeAreaService;

    private final IErpWarehouseAreaIntermService erpWarehouseAreaIntermService;

    private final IShopOrderWarehouseProductsService shopOrderWarehouseProductsService;

    private final IErpWarehouseProductsService erpWarehouseProductsService;

    private final IShopActivityService shopActivityService;

    private final IShopSecondkillActivityService shopSecondkillActivityService;

    private final IShopSeckillSkuWarehouseProductsService shopSeckillSkuWarehouseProductsService;

    private final IShopActivitySkuWarehouseProductsService shopActivitySkuWarehouseProductsService;

    private final RfidStatusLogTools rfidStatusLogTools;

    private final InventoryHandler inventoryHandler;
    private final SubInventoryHandler subInventoryHandler;

    @DLock(key = CacheKeyConstant.STOCK_LOCK)
    public synchronized void handle(ShopOrder shopOrder) {
        if(!OrderStatusEnum.PENDING_PAYMENT.getCode().equals(shopOrder.getStatus())){
            logger.info(shopOrder.getOrderSn() + "不是待付款状态");
            return;
        }
        // 1. 取消订单 商品库存回退处理
        this.handleOrderReturnInventory(shopOrder);

    }

    private void handleOrderReturnInventory(ShopOrder shopOrder) {
        ErpWarehouse warehouse;
        if (shopOrder.getWarehouseType().equals(WarehouseTypeEnum.OVERSEAS.getCode())) {
            ErpTakeArea takeArea = erpTakeAreaService.getOne(new LambdaQueryWrapper<ErpTakeArea>().eq(ErpTakeArea::getName, shopOrder.getTakeArea()));
            ErpWarehouseAreaInterm warehouseAreaInterm = erpWarehouseAreaIntermService.getOne(new LambdaQueryWrapper<ErpWarehouseAreaInterm>()
                    .eq(ErpWarehouseAreaInterm::getTakeAreaId, takeArea.getId())
                    .eq(ErpWarehouseAreaInterm::getIsMainWarehouse, 1));
            warehouse = erpWarehouseService.getById(warehouseAreaInterm.getWarehouseId());
        } else {
            //订单地区
            ErpArea area = erpAreaService.getOne(new LambdaQueryWrapper<ErpArea>().eq(ErpArea::getName, shopOrder.getReceiverProvince()));
            warehouse = erpWarehouseService.getByTypeAndAreaId(shopOrder.getWarehouseType(), area.getId());
        }
        List<ShopOrderItem> orderItemList = shopOrderItemService.list(new LambdaQueryWrapper<ShopOrderItem>().eq(ShopOrderItem::getOrderId, shopOrder.getId()));
        Map<Long, ShopOrderItem> commonMap = new HashMap<>(orderItemList.size());
        Map<Long, ShopOrderItem> activityMap = new HashMap<>(orderItemList.size());
        Map<Long, ShopOrderItem> seckillMap = new HashMap<>(orderItemList.size());
        for (ShopOrderItem shopOrderItem : orderItemList) {
            //1、普通商品
            if (shopOrderItem.getActivityType().equals(ActivityType.COMMON.getCode())) {
                List<ErpInventory> erpInventoryList = this.erpInventoryService.getInventory(warehouse.getId(),
                        shopOrderItem.getProductId(), shopOrderItem.getProductSkuId());
                if (erpInventoryList != null && erpInventoryList.size() > 0) {
                    commonMap.put(erpInventoryList.get(0).getId(), shopOrderItem);
                }
            }

            //2、精选活动商品
            if (shopOrderItem.getActivityType().equals(ActivityType.ACTIVITY.getCode())) {
                ShopActivitySku shopActivitySku = shopActivitySkuService.getByAcProductId(shopOrderItem.getActivityProductId(), null, shopOrderItem.getProductSkuId());
                activityMap.put(shopActivitySku.getId(), shopOrderItem);
            }

            //3、秒杀商品
            if (shopOrderItem.getActivityType().equals(ActivityType.SECKILL.getCode())) {
                ShopSeckillActivityTimeSku shopSeckillActivityTimeSku = shopSeckillActivityTimeSkuService.getByAcProductId(shopOrderItem.getSeckillProductId(), null, shopOrderItem.getProductSkuId());
                seckillMap.put(shopSeckillActivityTimeSku.getId(), shopOrderItem);
            }
        }
        //取消订单 回退库存，并生成流水
        if (!commonMap.isEmpty()) {
            for (Long id : commonMap.keySet()) {
                ShopOrderItem shopOrderItem = commonMap.get(id);
                ErpInventory erpInventory = erpInventoryService.getById(id);
//                ErpInventoryHistory erpInventoryHistory = new ErpInventoryHistory();
//                erpInventoryHistory.setWarehouseId(erpInventory.getWarehouseId());
//                erpInventoryHistory.setProductId(shopOrderItem.getProductId());
//                erpInventoryHistory.setSkuStockId(shopOrderItem.getProductSkuId());
//                erpInventoryHistory.setSourceType(SourceTypeEnums.cancelOrder.getCode());
//                erpInventoryHistory.setSourceId(shopOrderItem.getOrderId());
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
//                erpInventoryHistory.setCreateTime(new Date());

                erpInventory.setSalesInventory(erpInventory.getSalesInventory() + shopOrderItem.getProductQuantity().intValue());
//                erpInventory.setLockQuantity(erpInventory.getLockQuantity() - shopOrderItem.getProductQuantity().intValue());

//                erpInventoryHistoryService.save(erpInventoryHistory);
                erpInventoryService.updateById(erpInventory);
                //更新rfid表相关
                this.updateRfidProduct(shopOrderItem,WarehouseProductTypeEnum.COMMON);
            }
        }

        //精选活动商品 回退库存，并生成流水
        if (!activityMap.isEmpty()) {
            Map<String, SubInventorModel> oSubWarehouses = new HashMap<>();
            for (Long id : activityMap.keySet()) {
                ShopOrderItem shopOrderItem = activityMap.get(id);
                ShopActivitySku shopActivitySku = shopActivitySkuService.getById(id);
//                ErpInventoryHistory erpInventoryHistory = new ErpInventoryHistory();
//                erpInventoryHistory.setWarehouseId(warehouse.getId());
//                erpInventoryHistory.setProductId(shopOrderItem.getProductId());
//                erpInventoryHistory.setSkuStockId(shopOrderItem.getProductSkuId());
//                erpInventoryHistory.setSourceType(SourceTypeEnums.cancelOrder.getCode());
//                erpInventoryHistory.setSourceId(shopOrderItem.getOrderId());
//                erpInventoryHistory.setBeforeQuantity(shopActivitySku.getCount());
//                erpInventoryHistory.setChangeQuantity(shopOrderItem.getProductQuantity().intValue());
//                erpInventoryHistory.setAfterQuantity(shopActivitySku.getCount() + shopOrderItem.getProductQuantity().intValue());
//                erpInventoryHistory.setCreateTime(new Date());
//                erpInventoryHistoryService.save(erpInventoryHistory);
                ShopActivity shopActivity = shopActivityService.getBySkuId(shopActivitySku.getId());
                if(ShopActivityStatusEnums.THE_END.getCode().equals(shopActivity.getStatus())){
                    //库存流水
                    inventoryHandler.updateInventoryAndCreateHistory(shopOrderItem.getWarehouseId(),shopOrderItem.getProductId(), shopOrderItem.getProductSkuId(),
                            SourceTypeEnums.cancelOrder.getCode(),shopOrderItem.getOrderId(),"",
                            shopOrderItem.getErpUnitId(), shopOrderItem.getProductType(), shopOrderItem.getProductQuantity().intValue(),-shopOrderItem.getProductQuantity().intValue(),0 );
                    this.updateRfidProductAndSubInventory(shopOrderItem,WarehouseProductTypeEnum.ACTIVITY, oSubWarehouses);

                    for (Map.Entry<String, SubInventorModel> oitem : oSubWarehouses.entrySet()) {
                        SubInventorModel subInventorModel = oitem.getValue();
                        subInventoryHandler.updateSubInventoryAndCreateHistory(
                                subInventorModel.getWarehouseId(),
                                subInventorModel.getWarehouseSubId(),
                                subInventorModel.getProductId(),
                                subInventorModel.getSkuStockId(),
                                SourceTypeEnums.cancelOrder.getCode(),
                                shopOrderItem.getOrderId(),
                                "",
                                subInventorModel.getUnitId(),
                                subInventorModel.getProductType(),
                                subInventorModel.getQty().intValue(),
                                -subInventorModel.getQty().intValue(),
                                0);
                    }
                }else{
                    shopActivitySku.setSurplusStock(shopActivitySku.getSurplusStock() + shopOrderItem.getProductQuantity().intValue());
                    shopActivitySkuService.updateById(shopActivitySku);
                    this.updateRfidProduct(shopOrderItem,WarehouseProductTypeEnum.ACTIVITY);
                }
            }



        }

        //秒杀商品 回退库存，并生成流水
        if (!seckillMap.isEmpty()) {
            Map<String, SubInventorModel> oSubWarehouses = new HashMap<>();
            for (Long id : seckillMap.keySet()) {
                ShopOrderItem shopOrderItem = seckillMap.get(id);
                ShopSeckillActivityTimeSku shopSeckillActivityTimeSku = shopSeckillActivityTimeSkuService.getById(id);
//                ErpInventoryHistory erpInventoryHistory = new ErpInventoryHistory();
//                erpInventoryHistory.setWarehouseId(warehouse.getId());
//                erpInventoryHistory.setProductId(shopOrderItem.getProductId());
//                erpInventoryHistory.setSkuStockId(shopOrderItem.getProductSkuId());
//                erpInventoryHistory.setSourceType(SourceTypeEnums.cancelOrder.getCode());
//                erpInventoryHistory.setSourceId(shopOrderItem.getOrderId());
//                erpInventoryHistory.setBeforeQuantity(shopSeckillActivityTimeSku.getCount());
//                erpInventoryHistory.setChangeQuantity(shopOrderItem.getProductQuantity().intValue());
//                erpInventoryHistory.setAfterQuantity(shopSeckillActivityTimeSku.getCount() + shopOrderItem.getProductQuantity().intValue());
//                erpInventoryHistory.setCreateTime(new Date());
//                erpInventoryHistoryService.save(erpInventoryHistory);
                ShopSecondkillActivity shopSecondkillActivity = shopSecondkillActivityService.getBySkuId(shopSeckillActivityTimeSku.getId());
                if(ShopActivityStatusEnums.THE_END.getCode().equals(shopSecondkillActivity.getStatus())){
                    //库存流水
                    inventoryHandler.updateInventoryAndCreateHistory(shopOrderItem.getWarehouseId(),shopOrderItem.getProductId(), shopOrderItem.getProductSkuId(),
                            SourceTypeEnums.cancelOrder.getCode(),shopOrderItem.getOrderId(),"",
                            shopOrderItem.getErpUnitId(), shopOrderItem.getProductType(), shopOrderItem.getProductQuantity().intValue(),
                            -shopOrderItem.getProductQuantity().intValue(),0 );
                    this.updateRfidProductAndSubInventory(shopOrderItem,WarehouseProductTypeEnum.SECKILL, oSubWarehouses);
                    for (Map.Entry<String, SubInventorModel> oitem : oSubWarehouses.entrySet()) {
                        SubInventorModel subInventorModel = oitem.getValue();
                        subInventoryHandler.updateSubInventoryAndCreateHistory(
                                subInventorModel.getWarehouseId(),
                                subInventorModel.getWarehouseSubId(),
                                subInventorModel.getProductId(),
                                subInventorModel.getSkuStockId(),
                                SourceTypeEnums.cancelOrder.getCode(),
                                shopOrderItem.getOrderId(),
                                "",
                                subInventorModel.getUnitId(),
                                subInventorModel.getProductType(),
                                subInventorModel.getQty().intValue(),
                                -subInventorModel.getQty().intValue(),
                                0);
                    }
                }else{
                    shopSeckillActivityTimeSku.setSurplusStock(shopSeckillActivityTimeSku.getSurplusStock() + shopOrderItem.getProductQuantity().intValue());
                    shopSeckillActivityTimeSkuService.updateById(shopSeckillActivityTimeSku);
                    this.updateRfidProduct(shopOrderItem,WarehouseProductTypeEnum.SECKILL);
                }
            }
        }
    }

    private void updateRfidProductAndSubInventory(ShopOrderItem shopOrderItem,WarehouseProductTypeEnum warehouseProductTypeEnum, Map<String, SubInventorModel> map){
        List<ShopOrderWarehouseProducts> orderWarehouseProductsList = shopOrderWarehouseProductsService.getListByOrderItemId(shopOrderItem.getId());
        for(ShopOrderWarehouseProducts shopOrderWarehouseProducts:orderWarehouseProductsList){
            //商品退回得更新活动商品明细RFID状态
            if(warehouseProductTypeEnum.equals(WarehouseProductTypeEnum.ACTIVITY)) {
                ShopActivitySkuWarehouseProducts obj = shopActivitySkuWarehouseProductsService.getByWarehouseProductsId(shopOrderWarehouseProducts.getWarehouseProductsId(), ActivityStatusEnum.UNPAID.getCode());
                if(obj != null){
                    obj.setStatus(ActivityStatusEnum.SOLD_OUT.getCode());
                    shopActivitySkuWarehouseProductsService.updateById(obj);
                    offShelf(obj.getWarehouseProductsId(), obj.getActivitySkuId(), warehouseProductTypeEnum, map);
                }
            }else if(warehouseProductTypeEnum.equals(WarehouseProductTypeEnum.SECKILL)){
                ShopSeckillSkuWarehouseProducts obj = shopSeckillSkuWarehouseProductsService.getByWarehouseProductsId(shopOrderWarehouseProducts.getWarehouseProductsId(),ActivityStatusEnum.UNPAID.getCode());
                if(obj != null){
                    obj.setStatus(ActivityStatusEnum.SOLD_OUT.getCode());
                    shopSeckillSkuWarehouseProductsService.updateById(obj);
                    offShelf(obj.getWarehouseProductsId(), obj.getSeckillActivityTimeSkuId(), warehouseProductTypeEnum, map);
                }
            }
            shopOrderWarehouseProductsService.removeById(shopOrderWarehouseProducts.getId());
        }
    }

    private void offShelf(Long warehouseProductsId,Long activitySkuId, WarehouseProductTypeEnum type, Map<String, SubInventorModel> map){
        ErpWarehouseProducts erpWarehouseProducts = erpWarehouseProductsService.getById(warehouseProductsId);
        if ((erpWarehouseProducts.getWarehouseProductType()==WarehouseProductTypeEnum.SECKILL.getCode().intValue()||
                erpWarehouseProducts.getWarehouseProductType()==WarehouseProductTypeEnum.ACTIVITY.getCode().intValue())
                && erpWarehouseProducts.getStatus()== WarehouseProductsStatusEnum.LOCKED.getCode().intValue()){
            Long logId;
            if(type.equals(WarehouseProductTypeEnum.ACTIVITY)){
                logId = rfidStatusLogTools.save(erpWarehouseProducts, "精选活动下架(原)", RfidStatusLogOperateTypeEnum.ACTIVITY.getCode(), activitySkuId.toString());
            }else{
                logId = rfidStatusLogTools.save(erpWarehouseProducts, "秒杀活动下架(原)", RfidStatusLogOperateTypeEnum.SECKILL.getCode(), activitySkuId.toString());
            }

            erpWarehouseProducts.setWarehouseProductType(WarehouseProductTypeEnum.COMMON.getCode());
            erpWarehouseProducts.setStatus(WarehouseProductsStatusEnum.TO_SALE.getCode());
            erpWarehouseProducts.setUpdateTime(new Date());
            erpWarehouseProductsService.updateById(erpWarehouseProducts);
            if(type.equals(WarehouseProductTypeEnum.ACTIVITY)) {
                rfidStatusLogTools.save(erpWarehouseProducts, "精选活动下架(新)", RfidStatusLogOperateTypeEnum.ACTIVITY.getCode(), activitySkuId.toString(), logId);
            }else {
                rfidStatusLogTools.save(erpWarehouseProducts, "秒杀活动下架(新)", RfidStatusLogOperateTypeEnum.SECKILL.getCode(), activitySkuId.toString(), logId);
            }
            String SubWarehouseKey=erpWarehouseProducts.getSubwarehouseKey();
            SubInventorModel subInventorModel=map.get(SubWarehouseKey);
            if (subInventorModel== null) {
                subInventorModel=new SubInventorModel(erpWarehouseProducts.getWarehouseId(), erpWarehouseProducts.getWarehouseSubId(),
                        erpWarehouseProducts.getProductId(),erpWarehouseProducts.getSkuStockId(), 1L, erpWarehouseProducts.getUnitId(), erpWarehouseProducts.getProductType());
                map.put(SubWarehouseKey, subInventorModel);
            }else {
                subInventorModel.setQty(subInventorModel.getQty()+1);
            }
        }
    }

    private void updateRfidProduct(ShopOrderItem shopOrderItem,WarehouseProductTypeEnum warehouseProductTypeEnum){
//        ErpWarehouseProducts erpWarehouseProducts = null;
        //获取所有帮顶该活动规格商品的rfid商品
        List<ShopOrderWarehouseProducts> orderWarehouseProductsList = shopOrderWarehouseProductsService.getListByOrderItemId(shopOrderItem.getId());
        for(ShopOrderWarehouseProducts shopOrderWarehouseProducts:orderWarehouseProductsList){
            //商品退回得更新活动商品明细RFID状态
            if(warehouseProductTypeEnum.equals(WarehouseProductTypeEnum.ACTIVITY)) {
                ShopActivitySkuWarehouseProducts obj = shopActivitySkuWarehouseProductsService.getByWarehouseProductsId(shopOrderWarehouseProducts.getWarehouseProductsId(), ActivityStatusEnum.UNPAID.getCode());
                if(obj != null){
                    obj.setStatus(ActivityStatusEnum.TO_BE_SALES.getCode());
                    shopActivitySkuWarehouseProductsService.updateById(obj);
                }
            }else if(warehouseProductTypeEnum.equals(WarehouseProductTypeEnum.SECKILL)){
                ShopSeckillSkuWarehouseProducts obj = shopSeckillSkuWarehouseProductsService.getByWarehouseProductsId(shopOrderWarehouseProducts.getWarehouseProductsId(),ActivityStatusEnum.UNPAID.getCode());
                if(obj != null){
                    obj.setStatus(ActivityStatusEnum.TO_BE_SALES.getCode());
                    shopSeckillSkuWarehouseProductsService.updateById(obj);
                }
            }

//            if(warehouseProductTypeEnum.equals(WarehouseProductTypeEnum.COMMON)){
//                erpWarehouseProducts = erpWarehouseProductsService.getById(shopOrderWarehouseProducts.getWarehouseProductsId());
//                Long logId = this.rfidStatusLogTools.save(erpWarehouseProducts,"销售取消订单(原)", RfidStatusLogOperateTypeEnum.SALE.getCode(),shopOrderItem.getOrderId().toString());
//                erpWarehouseProducts.setWarehouseProductType(WarehouseProductTypeEnum.COMMON.getCode());
//                erpWarehouseProducts.setStatus(WarehouseProductsStatusEnum.TO_SALE.getCode());
//                erpWarehouseProductsService.updateById(erpWarehouseProducts);
//                this.rfidStatusLogTools.save(erpWarehouseProducts,"销售取消订单(新)", RfidStatusLogOperateTypeEnum.SALE.getCode(),shopOrderItem.getOrderId().toString(),logId);
//            }
            shopOrderWarehouseProductsService.removeById(shopOrderWarehouseProducts.getId());
        }
    }

//    public void updateRfidActivityProduct(ShopOrderItem shopOrderItem,WarehouseProductTypeEnum warehouseProductTypeEnum,Long activitySkuProductId){

//        List<ErpInventory> erpInventoryList = this.erpInventoryService.getInventory(shopOrderItem.getWarehouseId(),shopOrderItem.getProductId(),shopOrderItem.getProductSkuId());
//        if (erpInventoryList != null && erpInventoryList.size() > 0) {
//            ErpInventory erpInventory = erpInventoryList.get(0);

//            //变动后可用库存
//            Integer afterStock = erpInventory.getStockQuantity() + shopOrderItem.getProductQuantity().intValue();
//            //变动前可用库存
//            Integer afterLockStock = erpInventory.getLockQuantity() - shopOrderItem.getProductQuantity().intValue();
//
//            ErpInventoryHistory erpInventoryHistory = new ErpInventoryHistory();
//            erpInventoryHistory.setWarehouseId(shopOrderItem.getWarehouseId());
//            erpInventoryHistory.setProductId(shopOrderItem.getProductId());
//            erpInventoryHistory.setSkuStockId(shopOrderItem.getProductSkuId());
//            erpInventoryHistory.setSourceType(SourceTypeEnums.cancelOrder.getCode());
//            erpInventoryHistory.setSourceId(shopOrderItem.getOrderId());
//            erpInventoryHistory.setUnitId(shopOrderItem.getErpUnitId());
//
//            erpInventoryHistory.setBeforeQuantity(erpInventory.getStockQuantity());
//            erpInventoryHistory.setChangeQuantity(shopOrderItem.getProductQuantity().intValue());
//            erpInventoryHistory.setAfterQuantity(afterStock);
//
//            erpInventoryHistory.setLockBeforeQuantity(erpInventory.getLockQuantity());
//            erpInventoryHistory.setLockChangeQuantity(shopOrderItem.getProductQuantity().intValue());
//            erpInventoryHistory.setLockAfterQuantity(afterLockStock);
//
//            erpInventoryHistory.setCreateTime(new Date());
//            erpInventoryHistoryService.save(erpInventoryHistory);
//            erpInventory.setStockQuantity(erpInventory.getStockQuantity() + shopOrderItem.getProductQuantity().intValue());
//            erpInventory.setLockQuantity(erpInventory.getLockQuantity()-shopOrderItem.getProductQuantity().intValue());
//            erpInventoryService.updateById(erpInventory);
//        }

//        //删除相应关联
//        if(WarehouseProductTypeEnum.ACTIVITY.equals(warehouseProductTypeEnum)){
//            shopActivitySkuWarehouseProductsService.deleteByActivityId(activitySkuProductId);
//        }else if(WarehouseProductTypeEnum.SECKILL.equals(warehouseProductTypeEnum)){
//            shopSeckillSkuWarehouseProductsService.deleteByActivityId(activitySkuProductId);
//        }

//        this.updateRfidProduct(shopOrderItem,warehouseProductTypeEnum);
//    }
}
