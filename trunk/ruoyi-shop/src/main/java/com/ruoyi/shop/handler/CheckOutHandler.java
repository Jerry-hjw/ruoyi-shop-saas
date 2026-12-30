package com.ruoyi.shop.handler;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.utils.bean.BeanUtils;
import com.ruoyi.erp.common.enums.SourceTypeEnums;
import com.ruoyi.model.domain.*;
import com.ruoyi.erp.service.*;
import com.ruoyi.model.domain.*;
import com.ruoyi.shop.common.enums.ActivityType;
import com.ruoyi.shop.domain.*;
import com.ruoyi.shop.model.order.ShopOrderItemModel;
import com.ruoyi.shop.service.*;
import com.ruoyi.system.service.ISysUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component
public class CheckOutHandler extends Handler{
    private final IShopOrderService shopOrderService;
    private final IErpWarehouseService erpWarehouseService;
    private final IShopTakeDeliveryItemService shopTakeDeliveryItemService;
    private final IShopOrderItemService shopOrderItemService;
    private final IErpInventoryService erpInventoryService;
    private final IShopActivitySkuService shopActivitySkuService;
    private final IShopSeckillActivityTimeSkuService shopSeckillActivityTimeSkuService;
    private final IErpInventoryHistoryService erpInventoryHistoryService;
    private final IShopActivitySkuWarehouseService shopActivitySkuWarehouseService;
    private final IShopSeckillTimeSkuWarehouseService shopSeckillTimeSkuWarehouseService;
    private final ISysUserService sysUserService;
    private final IErpStockOutService erpStockOutService;
    private final IErpStockOutDetailService erpStockOutDetailService;

    public synchronized void handle(ErpTakeDeliveryRecord takeDeliveryRecord) {
        // 1.生成出仓单
        ErpStockOut stockOut = this.stockOut(takeDeliveryRecord);

        // 2.减冻结库存，出流水
        this.thawInventory(takeDeliveryRecord, stockOut);

    }

    private void thawInventory(ErpTakeDeliveryRecord takeDeliveryRecord, ErpStockOut stockOut) {
        ShopOrder order = shopOrderService.getById(takeDeliveryRecord.getOrderId());
        ErpWarehouse warehouse = erpWarehouseService.getById(order.getWarehouseId());
        List<ErpTakeDeliveryItem> takeDeliveryItemList = shopTakeDeliveryItemService.list(new LambdaQueryWrapper<ErpTakeDeliveryItem>()
                .eq(ErpTakeDeliveryItem:: getPickUpId, takeDeliveryRecord.getId()));

        Map<Long, ShopOrderItemModel> commonMap = new HashMap<>(takeDeliveryItemList.size());
        Map<Long, ShopOrderItemModel> activityMap = new HashMap<>(takeDeliveryItemList.size());
        Map<Long, ShopOrderItemModel> seckillMap = new HashMap<>(takeDeliveryItemList.size());
        for (ErpTakeDeliveryItem takeDeliveryItem : takeDeliveryItemList) {
            ShopOrderItemModel orderItemModel = new ShopOrderItemModel();
            ShopOrderItem orderItem = shopOrderItemService.getById(takeDeliveryItem.getOrderItemId());
            BeanUtils.copyNotNullProperties(orderItem, orderItemModel);
            orderItemModel.setProductQuantity(takeDeliveryItem.getTakeCount().longValue());
            //1、普通商品
            if (orderItemModel.getActivityType().equals(ActivityType.COMMON.getCode())) {
                ErpInventory erpInventory = this.erpInventoryService.getInventory(warehouse.getId(),
                        orderItemModel.getProductId(), orderItemModel.getProductSkuId()).get(0);
                commonMap.put(erpInventory.getId(), orderItemModel);
            }

            //2、精选活动商品
            if (orderItemModel.getActivityType().equals(ActivityType.ACTIVITY.getCode())) {
                ShopActivitySku shopActivitySku = shopActivitySkuService.getByAcProductId(orderItemModel.getActivityProductId(), null, orderItemModel.getProductSkuId());
                activityMap.put(shopActivitySku.getId(), orderItemModel);
            }

            //3、秒杀商品
            if (orderItemModel.getActivityType().equals(ActivityType.SECKILL.getCode())) {
                ShopSeckillActivityTimeSku shopSeckillActivityTimeSku = shopSeckillActivityTimeSkuService.getByAcProductId(orderItemModel.getSeckillProductId(), null, orderItemModel.getProductSkuId());
                seckillMap.put(shopSeckillActivityTimeSku.getId(), orderItemModel);
            }
        }

        //如果校验通过生成库存流水 并 减去库存数
        if (!commonMap.isEmpty()) {
            for (Long id : commonMap.keySet()) {
                ShopOrderItemModel orderItemModel = commonMap.get(id);
                ErpInventory erpInventory = erpInventoryService.getById(id);
                ErpInventoryHistory erpInventoryHistory = new ErpInventoryHistory();
                erpInventoryHistory.setWarehouseId(erpInventory.getWarehouseId());
                erpInventoryHistory.setProductId(orderItemModel.getProductId());
                erpInventoryHistory.setSkuStockId(orderItemModel.getProductSkuId());
                erpInventoryHistory.setSourceType(SourceTypeEnums.stockOut.getCode());
                erpInventoryHistory.setSourceId(stockOut.getId());

                //冻结变动前数量
                erpInventoryHistory.setLockBeforeQuantity(erpInventory.getLockQuantity());
                //冻结变动数量
                erpInventoryHistory.setLockChangeQuantity(orderItemModel.getProductQuantity().intValue());
                //冻结变动后数量
                erpInventoryHistory.setLockAfterQuantity(erpInventory.getLockQuantity() - orderItemModel.getProductQuantity().intValue());
                erpInventoryHistory.setUnitId(erpInventory.getUnitId());
                erpInventoryHistory.setCreateTime(new Date());

                erpInventory.setLockQuantity(erpInventory.getLockQuantity() - orderItemModel.getProductQuantity().intValue());

                erpInventoryHistoryService.save(erpInventoryHistory);
                erpInventoryService.updateById(erpInventory);
            }
        }

        //精选活动商品生成库存流水并减库存
        if (!activityMap.isEmpty()) {
            for (Long id : activityMap.keySet()) {
                ShopOrderItemModel orderItemModel = activityMap.get(id);
                ShopActivitySku shopActivitySku = shopActivitySkuService.getById(id);
                ErpWarehouse erpWarehouse;
                ShopActivitySkuWarehouse shopActivitySkuWarehouse = shopActivitySkuWarehouseService.getOne(new LambdaQueryWrapper<ShopActivitySkuWarehouse>()
                        .eq(ShopActivitySkuWarehouse::getActivitySkuId, shopActivitySku.getId())
                        .gt(ShopActivitySkuWarehouse::getCount, 0));
                erpWarehouse = erpWarehouseService.getById(shopActivitySkuWarehouse.getWarehouseId());
                ErpInventory erpInventory = this.erpInventoryService.getInventory(warehouse.getId(),
                        orderItemModel.getProductId(), orderItemModel.getProductSkuId()).get(0);
                ErpInventoryHistory erpInventoryHistory = new ErpInventoryHistory();
                erpInventoryHistory.setWarehouseId(erpWarehouse.getId());
                erpInventoryHistory.setProductId(orderItemModel.getProductId());
                erpInventoryHistory.setSkuStockId(orderItemModel.getProductSkuId());
                erpInventoryHistory.setSourceType(SourceTypeEnums.stockOut.getCode());
                erpInventoryHistory.setSourceId(stockOut.getId());
                erpInventoryHistory.setLockBeforeQuantity(erpInventory.getLockQuantity());
                erpInventoryHistory.setLockChangeQuantity(orderItemModel.getProductQuantity().intValue());
                erpInventoryHistory.setLockAfterQuantity(erpInventory.getLockQuantity() - orderItemModel.getProductQuantity().intValue());
                erpInventoryHistory.setCreateTime(new Date());

                erpInventory.setLockQuantity(erpInventory.getLockQuantity() - orderItemModel.getProductQuantity().intValue());
                erpInventoryHistoryService.save(erpInventoryHistory);
                erpInventoryService.updateById(erpInventory);
            }
        }

        //秒杀商品生成库存流水并减库存
        if (!seckillMap.isEmpty()) {
            for (Long id : seckillMap.keySet()) {
                ShopOrderItemModel orderItemModel = seckillMap.get(id);
                ShopSeckillActivityTimeSku shopSeckillActivityTimeSku = shopSeckillActivityTimeSkuService.getById(id);
                ErpWarehouse erpWarehouse;
                ErpInventoryHistory erpInventoryHistory = new ErpInventoryHistory();
                ShopSeckillTimeSkuWarehouse shopSeckillTimeSkuWarehouse = shopSeckillTimeSkuWarehouseService.getOne(new LambdaQueryWrapper<ShopSeckillTimeSkuWarehouse>()
                        .eq(ShopSeckillTimeSkuWarehouse::getSeckillTimeSkuId, shopSeckillActivityTimeSku.getId())
                        .gt(ShopSeckillTimeSkuWarehouse::getCount, 0));
                erpWarehouse = erpWarehouseService.getById(shopSeckillTimeSkuWarehouse.getWarehouseId());
                ErpInventory erpInventory = this.erpInventoryService.getInventory(warehouse.getId(),
                        orderItemModel.getProductId(), orderItemModel.getProductSkuId()).get(0);
                erpInventoryHistory.setWarehouseId(erpWarehouse.getId());
                erpInventoryHistory.setProductId(orderItemModel.getProductId());
                erpInventoryHistory.setSkuStockId(orderItemModel.getProductSkuId());
                erpInventoryHistory.setSourceType(SourceTypeEnums.stockOut.getCode());
                erpInventoryHistory.setSourceId(stockOut.getId());
                erpInventoryHistory.setLockBeforeQuantity(erpInventory.getLockQuantity());
                erpInventoryHistory.setLockChangeQuantity(orderItemModel.getProductQuantity().intValue());
                erpInventoryHistory.setLockAfterQuantity(erpInventory.getLockQuantity() - orderItemModel.getProductQuantity().intValue());
                erpInventoryHistory.setCreateTime(new Date());

                erpInventory.setLockQuantity(erpInventory.getLockQuantity() - orderItemModel.getProductQuantity().intValue());
                erpInventoryHistoryService.save(erpInventoryHistory);
                erpInventoryService.updateById(erpInventory);
            }
        }
    }

    private ErpStockOut stockOut(ErpTakeDeliveryRecord takeDeliveryRecord) {
        ShopOrder order = shopOrderService.getById(takeDeliveryRecord.getOrderId());
        SysUser user = sysUserService.selectUserByUserName("admin");
        ErpWarehouse warehouse = erpWarehouseService.getById(order.getWarehouseId());
        List<ErpTakeDeliveryItem> takeDeliveryItemList = shopTakeDeliveryItemService.list(new LambdaQueryWrapper<ErpTakeDeliveryItem>()
                .eq(ErpTakeDeliveryItem:: getPickUpId, takeDeliveryRecord.getId()));
        ErpStockOut erpStockOut = new ErpStockOut();
        erpStockOut.setWarehouseId(warehouse.getId());
        erpStockOut.setOutTime(new Date());
        erpStockOut.setCreator(user.getId());
        erpStockOut.setApproveTime(new Date());
        erpStockOut.setApprover(user.getId());
        erpStockOut.setStatus(1);//已审批
        erpStockOut.setStockOutType(0);//销售类型
        erpStockOut.setCreateTime(new Date());
        erpStockOutService.save(erpStockOut);
        for (ErpTakeDeliveryItem takeDeliveryItem : takeDeliveryItemList) {
            ShopOrderItemModel orderItemModel = new ShopOrderItemModel();
            ErpStockOutDetail stockOutDetail = new ErpStockOutDetail();
            ShopOrderItem orderItem = shopOrderItemService.getById(takeDeliveryItem.getOrderItemId());
            BeanUtils.copyNotNullProperties(orderItem, orderItemModel);
            orderItemModel.setProductQuantity(takeDeliveryItem.getTakeCount().longValue());
            stockOutDetail.setStockOutId(erpStockOut.getId());
            stockOutDetail.setProductId(orderItemModel.getProductId());
            stockOutDetail.setSkuStockId(orderItemModel.getProductSkuId());
            stockOutDetail.setOutQty(takeDeliveryItem.getTakeCount());
            stockOutDetail.setUnitId(orderItem.getErpUnitId());
            erpStockOutDetailService.save(stockOutDetail);
        }
        return erpStockOut;
    }
}
