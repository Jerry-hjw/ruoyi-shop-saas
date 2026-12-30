package com.ruoyi.shop.handler;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.DLock;
import com.ruoyi.erp.common.constant.CacheKeyConstant;
import com.ruoyi.erp.common.enums.WarehouseProductTypeEnum;
import com.ruoyi.erp.common.enums.WarehouseProductsStatusEnum;
import com.ruoyi.model.domain.*;
import com.ruoyi.erp.service.*;
import com.ruoyi.model.domain.*;
import com.ruoyi.model.exception.ApiErrorCode;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.shop.common.enums.*;
import com.ruoyi.shop.domain.*;
import com.ruoyi.shop.service.*;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component
public class PlaceOrderHandler extends Handler {

    private static final Logger logger = LoggerFactory.getLogger(PlaceOrderHandler.class);

    private final IShopOrderItemService shopOrderItemService;

    private final IErpInventoryService erpInventoryService;

    private final IErpSubInventoryService erpSubInventoryService;

    private final IShopActivitySkuService shopActivitySkuService;

    private final IShopSeckillActivityTimeSkuService shopSeckillActivityTimeSkuService;

//    private final IShopActivitySkuWarehouseService shopActivitySkuWarehouseService;
//
//    private final IShopSeckillTimeSkuWarehouseService shopSeckillTimeSkuWarehouseService;

    private final IErpWarehouseProductsService erpWarehouseProductsService;

    private final IShopOrderWarehouseProductsService shopOrderWarehouseProductsService;

    private final IShopSeckillSkuWarehouseProductsService shopSeckillSkuWarehouseProductsService;

    private final IShopActivitySkuWarehouseProductsService shopActivitySkuWarehouseProductsService;

    //独立事务，执行完立即提交
    public void handleOrderInventory(ShopTakeDeliverySalespoint salespoint, Long warehouseId, Long pWarehouseSubId,  List<ShopOrderItem> orderItemList) {

        Map<Long, ShopOrderItem> commonMap = new HashMap<>(orderItemList.size());
        Map<Long, ShopOrderItem> activityMap = new HashMap<>(orderItemList.size());
        Map<Long, ShopOrderItem> seckillMap = new HashMap<>(orderItemList.size());

        for (ShopOrderItem shopOrderItem : orderItemList) {
            //1、普通商品
            if (shopOrderItem.getActivityType().equals(ActivityType.COMMON.getCode())) {
                ErpInventory erpInventory = this.erpInventoryService.getInventory(warehouseId,
                        shopOrderItem.getProductId(), shopOrderItem.getProductSkuId()).get(0);
                commonMap.put(erpInventory.getId(), shopOrderItem);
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
        //如果校验通过生成库存流水 并 减去库存数
        if (!commonMap.isEmpty()) {
            if (salespoint == null || !SalesPointTypeEnum.FRANCHISE.getCode().equals(salespoint.getPointType())) {
                for (Long id : commonMap.keySet()) {
                    ShopOrderItem shopOrderItem = commonMap.get(id);
                    ErpInventory erpInventory = erpInventoryService.getById(id);
                    if (erpInventory.getSalesInventory() == null || erpInventory.getSalesInventory() < shopOrderItem.getProductQuantity()) {
                        throw new ApiException(ApiErrorCode.CODE_01.getCode(), "库存不足");
                    }else {
                        logger.info("==========商品:"+erpInventory.getProductId()+"====销售库存"+erpInventory.getSalesInventory());
                        erpInventory.setSalesInventory(erpInventory.getSalesInventory() - shopOrderItem.getProductQuantity().intValue());
                        erpInventoryService.updateById(erpInventory);
                    }
                    ErpSubInventory erpSubInventory = erpSubInventoryService.getSubInventory(warehouseId, pWarehouseSubId, shopOrderItem.getProductId(), shopOrderItem.getProductSkuId());
                    if(erpSubInventory!= null && erpSubInventory.getSalesInventory() != null){
                        erpSubInventory.setSalesInventory(erpSubInventory.getSalesInventory() - shopOrderItem.getProductQuantity().intValue());
                        erpSubInventoryService.updateById(erpSubInventory);
                    }
                }
            }

        }

        //精选活动商品生成库存流水并减库存
        if (!activityMap.isEmpty()) {
            for (Long id : activityMap.keySet()) {
                ShopOrderItem shopOrderItem = activityMap.get(id);
                ShopActivitySku shopActivitySku = shopActivitySkuService.getById(id);
                if (shopActivitySku.getSurplusStock() < shopOrderItem.getProductQuantity()) {
                    throw new ApiException(ApiErrorCode.CODE_01.getCode(), "库存不足");
                }else {
                    shopActivitySku.setSurplusStock(shopActivitySku.getSurplusStock() - shopOrderItem.getProductQuantity().intValue());
                    shopActivitySkuService.updateById(shopActivitySku);
                }
            }
        }

        //秒杀商品生成库存流水并减库存
        if (!seckillMap.isEmpty()) {
            for (Long id : seckillMap.keySet()) {
                ShopOrderItem shopOrderItem = seckillMap.get(id);
                ShopSeckillActivityTimeSku shopSeckillActivityTimeSku = shopSeckillActivityTimeSkuService.getById(id);
                if (shopSeckillActivityTimeSku.getSurplusStock() < shopOrderItem.getProductQuantity()) {
                    throw new ApiException(ApiErrorCode.CODE_01.getCode(), "库存不足");
                }else {
                    shopSeckillActivityTimeSku.setSurplusStock(shopSeckillActivityTimeSku.getSurplusStock() - shopOrderItem.getProductQuantity().intValue());
                    shopSeckillActivityTimeSkuService.updateById(shopSeckillActivityTimeSku);
                }
            }
        }

    }

    public void updateRefidRelated(ShopOrder shopOrder){
        long beginTime = System.currentTimeMillis();
        if(SourceTypeEnum.OFFLINE.getCode().equals(shopOrder.getSourceType())){
            return;
        }
        List<ShopOrderItem> shopOrderItemList = shopOrderItemService.getOrderItemListByOrderId(shopOrder.getId());
        List<ErpWarehouseProducts> erpWarehouseProductsList ;
        ErpWarehouseProducts erpWarehouseProducts ;
        for(ShopOrderItem shopOrderItem:shopOrderItemList){
            long time = System.currentTimeMillis();
            // 线下销售订单不会有活动商品或秒杀商品
            if(ActivityType.COMMON.getCode().equals(shopOrderItem.getActivityType())){
                if (SourceTypeEnum.OFFLINE.getCode().equals(shopOrder.getSourceType())) {
                    erpWarehouseProductsList = this.getNoOrderListForSubWarehouse(shopOrderItem.getWarehouseId(), shopOrder.getWarehouseSubId(),
                            shopOrderItem.getProductId(),shopOrderItem.getProductSkuId(), WarehouseProductsStatusEnum.LOCKED.getCode(), WarehouseProductTypeEnum.COMMON.getCode());
                } else {
                    erpWarehouseProductsList = this.getNoOrderList(shopOrderItem.getWarehouseId(),shopOrderItem.getProductId(),shopOrderItem.getProductSkuId(), WarehouseProductsStatusEnum.LOCKED.getCode(), WarehouseProductTypeEnum.COMMON.getCode());
                }
                long time1 = System.currentTimeMillis();
                logger.info("get erpWarehouseProductsList处理执行时长：{} 毫秒.",(time1-time));

                for(int i=0;i<shopOrderItem.getProductQuantity();i++){
                    erpWarehouseProducts = erpWarehouseProductsList.get(i);
                    this.updateRfid(erpWarehouseProducts,shopOrder,shopOrderItem);
                    long time2 = System.currentTimeMillis();
                    logger.info("time2updateRfid处理执行时长：{} 毫秒.",(time2-time1));

                }
            }else if(ActivityType.ACTIVITY.getCode().equals(shopOrderItem.getActivityType())){
                ShopActivitySku shopActivitySku = shopActivitySkuService.getByAcProductId(shopOrderItem.getActivityProductId(),null,shopOrderItem.getProductSkuId());
                List<ShopActivitySkuWarehouseProducts> shopActivitySkuWarehouseProductsList = shopActivitySkuWarehouseProductsService.getNoOrderListByActivityId(shopActivitySku.getId());
                long intPurchaseQty=shopOrderItem.getProductQuantity();
                if (intPurchaseQty<=shopActivitySkuWarehouseProductsList.size()){
                    for(int i=0;i<intPurchaseQty;i++){
                        long time3 = System.currentTimeMillis();
                        ShopActivitySkuWarehouseProducts activityProduct = shopActivitySkuWarehouseProductsList.get(i);
                        activityProduct.setStatus(ActivityStatusEnum.UNPAID.getCode());
                        shopActivitySkuWarehouseProductsService.updateById(activityProduct);

                        erpWarehouseProducts = erpWarehouseProductsService.getById(activityProduct.getWarehouseProductsId());
                        this.updateRfid(erpWarehouseProducts,shopOrder,shopOrderItem);
                        long time4 = System.currentTimeMillis();
                        logger.info("ACTIVITYupdateRfid处理执行时长：{} 毫秒.",(time4-time3));
                    }
                }else{
                    throw new RuntimeException(shopOrderItem.getSeckillProductId().toString()+"精选活动数量不足");
                }
            }else if(ActivityType.SECKILL.getCode().equals(shopOrderItem.getActivityType())){
                ShopSeckillActivityTimeSku shopSeckillActivityTimeSku = shopSeckillActivityTimeSkuService.getByAcProductId(shopOrderItem.getSeckillProductId(),null,shopOrderItem.getProductSkuId());
                List<ShopSeckillSkuWarehouseProducts> shopSeckillSkuWarehouseProductsList = shopSeckillSkuWarehouseProductsService.getNoOrderListByActivityId(shopSeckillActivityTimeSku.getId());
                long intPurchaseQty=shopOrderItem.getProductQuantity();
                if (intPurchaseQty<=shopSeckillSkuWarehouseProductsList.size()){
                    for(int i=0;i<intPurchaseQty;i++){
                        long time5 = System.currentTimeMillis();
                        ShopSeckillSkuWarehouseProducts seckillProduct = shopSeckillSkuWarehouseProductsList.get(i);
                        seckillProduct.setStatus(ActivityStatusEnum.UNPAID.getCode());
                        shopSeckillSkuWarehouseProductsService.updateById(seckillProduct);
                        erpWarehouseProducts = erpWarehouseProductsService.getById(seckillProduct.getWarehouseProductsId());
                        this.updateRfid(erpWarehouseProducts,shopOrder,shopOrderItem);
                        long time6 = System.currentTimeMillis();
                        logger.info("SECKILLupdateRfid处理执行时长：{} 毫秒.",(time6-time5));
                    }
                }else{
                    throw new RuntimeException(shopOrderItem.getSeckillProductId().toString()+"秒杀活动数量不足");
                }

            }

        }
        long endTime = System.currentTimeMillis();
        logger.info("updateRfidfinal处理执行时长：{} 毫秒.",(endTime-beginTime));
    }

    public void updateRfid(ErpWarehouseProducts erpWarehouseProducts,ShopOrder shopOrder,ShopOrderItem shopOrderItem){
        shopOrderWarehouseProductsService.saveOrderWarehouseProducts(shopOrder.getId(),erpWarehouseProducts.getId(),shopOrderItem.getId());
    }

    public List<ErpWarehouseProducts> getNoOrderList(Long WarehouseId, Long productId, Long skuStockId,Integer status,Integer warehouseProductType){
        List<ErpWarehouseProducts> all = erpWarehouseProductsService.getByProductInfoStatusAndType(WarehouseId,productId,skuStockId, status, warehouseProductType);
        List<ErpWarehouseProducts> list = new ArrayList<>();
        for(ErpWarehouseProducts erpWarehouseProducts:all){
            if(!shopOrderWarehouseProductsService.checkWarehouseProducts(erpWarehouseProducts.getId())){
                list.add(erpWarehouseProducts);
            }

        }
        return list;
       // return erpWarehouseProductsService.getByProductInfoStatusAndType(WarehouseId,productId,skuStockId, status, warehouseProductType);
    }

    public List<ErpWarehouseProducts> getNoOrderListForSubWarehouse(Long WarehouseId, Long wareshouseSubId, Long productId, Long skuStockId,Integer status,Integer warehouseProductType){
        List<ErpWarehouseProducts> all = erpWarehouseProductsService.getByProductInfoStatusAndType(WarehouseId, wareshouseSubId, productId,skuStockId, status, warehouseProductType);
        List<ErpWarehouseProducts> list = new ArrayList<>();
        for(ErpWarehouseProducts erpWarehouseProducts:all){
            if(!shopOrderWarehouseProductsService.checkWarehouseProducts(erpWarehouseProducts.getId())){
                list.add(erpWarehouseProducts);
            }
        }
        return list;
       // return all;
    }

}
