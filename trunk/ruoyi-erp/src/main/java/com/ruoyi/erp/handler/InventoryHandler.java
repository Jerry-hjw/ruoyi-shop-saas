package com.ruoyi.erp.handler;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.redis.CacheUtil;
import com.ruoyi.erp.common.constant.CacheKeyConstant;
import com.ruoyi.model.domain.ErpInventory;
import com.ruoyi.model.domain.ErpInventoryHistory;
import com.ruoyi.erp.service.IErpInventoryHistoryService;
import com.ruoyi.erp.service.IErpInventoryService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;

/**
 * 库存、库存流水相关 handler
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component
public class InventoryHandler extends Handler {

    private final Logger logger = LoggerFactory.getLogger(InventoryHandler.class);
    private final IErpInventoryService inventoryService;
    private final IErpInventoryHistoryService inventoryHistoryService;
    private final SubInventoryHandler subInventoryHandler;

    public void updateInventoryAndCalCost(Long warehouseId, Long subWarehouseId, Long productId, Long skuStockId,
                                          Integer sourceType, Long sourceId, String remark, Long unitId, int productType,
                                          int changeQuantity, int lockChangeQuantity, BigDecimal price) {

        // ② 更新子库存记录
        subInventoryHandler.updateSubInventoryAndCreateHistory(warehouseId, subWarehouseId, productId, skuStockId, sourceType,
                sourceId, remark, unitId, productType, changeQuantity, lockChangeQuantity, 0);
        updateInventoryAndCalCost(warehouseId, productId, skuStockId, sourceType, sourceId, remark, unitId, productType, changeQuantity,
                lockChangeQuantity, price);
    }

    private void updateInventoryAndCalCost(Long warehouseId, Long productId, Long skuStockId,
                                           Integer sourceType, Long sourceId, String remark, Long unitId, Integer productType,
                                           int changeQuantity, int lockChangeQuantity, BigDecimal newPrice) {
        // ① 获取库存记录
        ErpInventory oldInventory = this.getInventory(warehouseId, productId, skuStockId);
        if (oldInventory == null) {
            oldInventory = new ErpInventory(warehouseId, productId, skuStockId, unitId, productType);
        }

        int beforeStockQuantity = oldInventory.getStockQuantity() == null ? 0 : oldInventory.getStockQuantity();
        int beforeLockStockQuantity = oldInventory.getLockQuantity() == null ? 0 : oldInventory.getLockQuantity();
        // ② 更新库存记录
        ErpInventory newInventory = this.updateInventory(oldInventory, changeQuantity, lockChangeQuantity, 0, newPrice);

        // ③ 创建库存流水
        this.CreateInventoryHistory(warehouseId, productId, skuStockId, newInventory.getUnitId(), sourceType, sourceId, remark,
                beforeStockQuantity, changeQuantity, newInventory.getStockQuantity(), beforeLockStockQuantity, lockChangeQuantity,
                newInventory.getLockQuantity(), 0, 0, 0);
    }

    public ErpInventory updateInventoryAndCreateHistory(Long warehouseId, Long subWarehouseId, Long productId, Long skuStockId,
                                                        Integer sourceType, Long sourceId, String remark, Long unitId, Integer productType,
                                                        int changeQuantity, int lockChangeQuantity, int constituteChangeQuantity) {

//        // ① 获取库存记录
//        ErpInventory oldInventory = this.getInventory(warehouseId, productId, skuStockId);
//        if (oldInventory==null){
//            oldInventory=new ErpInventory(warehouseId,productId,skuStockId,0L,0);
//        }
//        Integer beforeStockQuantity = oldInventory.getStockQuantity();
//        Integer beforeLockStockQuantity = oldInventory.getLockQuantity();
//        Integer beforeConstituteStockQuantity = oldInventory.getConstituteQuantity();
//
//        // ② 更新库存记录
//        ErpInventory newInventory = this.updateInventory(oldInventory, changeQuantity, lockChangeQuantity, constituteChangeQuantity);
//
//        // ③ 创建库存流水
//        this.CreateInventoryHistory(warehouseId, productId, skuStockId, newInventory.getUnitId(), sourceType, sourceId, remark,
//                beforeStockQuantity, changeQuantity, newInventory.getStockQuantity(),
//                beforeLockStockQuantity, lockChangeQuantity, newInventory.getLockQuantity(),
//                beforeConstituteStockQuantity, constituteChangeQuantity, newInventory.getConstituteQuantity()
//        );

        // ② 更新子库存记录
        subInventoryHandler.updateSubInventoryAndCreateHistory(warehouseId, subWarehouseId, productId, skuStockId, sourceType,
                sourceId, remark, unitId, productType, changeQuantity, lockChangeQuantity, constituteChangeQuantity);
        ErpInventory erpInventory = updateInventoryAndCreateHistory(warehouseId, productId, skuStockId, sourceType, sourceId, remark, unitId,
                productType, changeQuantity, lockChangeQuantity, constituteChangeQuantity);
        return erpInventory;

    }

    public ErpInventory updateInventoryAndCreateHistory(Long warehouseId, Long productId, Long skuStockId,
                                                        Integer sourceType, Long sourceId, String remark, Long unitId, Integer productType,
                                                        int changeQuantity, int lockChangeQuantity, int constituteChangeQuantity) {

        // ① 获取库存记录
        ErpInventory oldInventory = this.getInventory(warehouseId, productId, skuStockId);
        if (oldInventory == null) {
            oldInventory = new ErpInventory(warehouseId, productId, skuStockId, unitId, productType);
        }
        int beforeStockQuantity = oldInventory.getStockQuantity() == null ? 0 : oldInventory.getStockQuantity();
        int beforeLockStockQuantity = oldInventory.getLockQuantity() == null ? 0 : oldInventory.getLockQuantity();
        int beforeConstituteStockQuantity = oldInventory.getConstituteQuantity() == null ? 0 : oldInventory.getConstituteQuantity();

        // ② 更新库存记录
        ErpInventory newInventory = this.updateInventory(oldInventory, changeQuantity, lockChangeQuantity, constituteChangeQuantity, BigDecimal.valueOf(0));
        newInventory.setConstituteQuantity(newInventory.getConstituteQuantity() != null ? newInventory.getConstituteQuantity() : 0);
        newInventory.setLockQuantity(newInventory.getLockQuantity() != null ? newInventory.getLockQuantity() : 0);

        // ③ 创建库存流水
        this.CreateInventoryHistory(warehouseId, productId, skuStockId, newInventory.getUnitId(), sourceType, sourceId, remark,
                beforeStockQuantity, changeQuantity, newInventory.getStockQuantity(),
                beforeLockStockQuantity, lockChangeQuantity, newInventory.getLockQuantity(),
                beforeConstituteStockQuantity, constituteChangeQuantity, newInventory.getConstituteQuantity()
        );
        return newInventory;
    }

    private ErpInventory updateInventory(ErpInventory inventory, int changeQuantity, int lockChangeQuantity,
                                         int constituteChangeQuantity, BigDecimal newPrice) {
        try {
            CacheUtil.getLock(CacheKeyConstant.STOCK_LOCK);
            logger.info("加锁成功:" + CacheKeyConstant.STOCK_LOCK);
            if (inventory.getStockQuantity() == null) {
                inventory.setStockQuantity(0);
            }
            if (inventory.getLockQuantity() == null) {
                inventory.setLockQuantity(0);
            }
            if (inventory.getConstituteQuantity() == null) {
                inventory.setConstituteQuantity(0);
            }
            int oldStockQuantity;
            int newStockQuantity;
            int totalStockQty = inventory.getStockQuantity();
            totalStockQty += inventory.getLockQuantity();
            totalStockQty += inventory.getConstituteQuantity();
            if (changeQuantity != 0) {
                oldStockQuantity = inventory.getStockQuantity() == null ? 0 : inventory.getStockQuantity();
                newStockQuantity = oldStockQuantity + changeQuantity;
                if (newStockQuantity < 0) {
                    throw new RuntimeException("当前库存不足，无法进行该操作。inventoryID：" + inventory.getId() + "，修改库存数为：" + changeQuantity);
                }
                inventory.setStockQuantity(newStockQuantity);
            }
            if (lockChangeQuantity != 0) {
                oldStockQuantity = inventory.getLockQuantity() == null ? 0 : inventory.getLockQuantity();
                newStockQuantity = oldStockQuantity + lockChangeQuantity;
                if (newStockQuantity < 0) {
                    throw new RuntimeException("当前库存不足，无法进行该操作。inventoryID：" + inventory.getId() + "，修改冻结库存数为：" + lockChangeQuantity);
                }
                inventory.setLockQuantity(newStockQuantity);
            }
            if (constituteChangeQuantity != 0) {
                oldStockQuantity = inventory.getConstituteQuantity() == null ? 0 : inventory.getConstituteQuantity();
                newStockQuantity = oldStockQuantity + constituteChangeQuantity;
                if (newStockQuantity < 0) {
                    throw new RuntimeException("当前库存不足，无法进行该操作。inventoryID：" + inventory.getId() + "，修改套装库存数为：" + constituteChangeQuantity);
                }
                inventory.setConstituteQuantity(newStockQuantity);
            }
            if (newPrice.compareTo(BigDecimal.ZERO) > 0 && !newPrice.equals(inventory.getUnitCost())) {
                BigDecimal oldstockQuantity = BigDecimal.valueOf(totalStockQty);
                BigDecimal inQty = BigDecimal.valueOf(changeQuantity + lockChangeQuantity + constituteChangeQuantity);
                int newTotalStockQty = totalStockQty + changeQuantity + lockChangeQuantity + constituteChangeQuantity;
                BigDecimal oldUnitCost = inventory.getUnitCost() != null ? inventory.getUnitCost() : BigDecimal.ZERO;
                BigDecimal unitCost;
                if (newTotalStockQty == 0) {
//                        unitCost = ((stockQuantity) * oldUnitCost + inNumber * price);
                    unitCost = oldUnitCost.add(newPrice).divide(BigDecimal.valueOf(2), 2, RoundingMode.HALF_UP);
                } else {
//                        unitCost =((stockQuantity) * oldUnitCost + inNumber * price) / ((stockQuantity) + inNumber);
                    unitCost = (oldstockQuantity.multiply(oldUnitCost).add(inQty.multiply(newPrice))).divide(oldstockQuantity.add(inQty), 2, RoundingMode.HALF_UP);
                }
                inventory.setUnitCost(unitCost);
            }
            if (inventory.getId() == null) {
                inventoryService.save(inventory);
            } else {
                inventoryService.updateById(inventory);
            }
        } catch (Exception e) {
            logger.info(e.getMessage(), e);
        } finally {
            CacheUtil.unlock(CacheKeyConstant.STOCK_LOCK);
            logger.info("返回解锁:" + CacheKeyConstant.STOCK_LOCK);
        }
        return inventory;
    }

    private ErpInventory getInventory(Long warehouseId, Long productId, Long skuStockId) {
        LambdaQueryWrapper<ErpInventory> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ErpInventory::getWarehouseId, warehouseId);
        lqw.eq(ErpInventory::getProductId, productId);
        if (skuStockId != null) {
            lqw.eq(ErpInventory::getSkuStockId, skuStockId);
        }
        if (skuStockId == null) {
            lqw.isNull(ErpInventory::getSkuStockId);
        }

        /* if (inventory == null) {
            throw new RuntimeException("找不到库存，仓库ID：" + warehouseId + "，商品ID：" + productId + "，规格ID：" + skuStockId);
        }*/
        return this.inventoryService.getOne(lqw);
    }

    private void CreateInventoryHistory(Long warehouseId, Long productId, Long skuStockId,
                                        Long unitId, Integer sourceType, Long sourceId, String remark,
                                        int beforeQuantity, int changeQuantity, int afterQuantity,
                                        int lockBeforeQuantity, int lockChangeQuantity, int lockAfterQuantity,
                                        int constituteBeforeQuantity, int constituteChangeQuantity, int constituteAfterQuantity) {

        ErpInventoryHistory history = new ErpInventoryHistory();

        history.setCreateTime(new Date());
        history.setWarehouseId(warehouseId);
        history.setProductId(productId);
        history.setSkuStockId(skuStockId);
        history.setUnitId(unitId);
        history.setSourceType(sourceType); // SourceTypeEnums.bondedOut.getCode()
        history.setSourceId(sourceId);
        history.setRemark(remark);

        if (changeQuantity != 0) {
            history.setBeforeQuantity(beforeQuantity);
            history.setChangeQuantity(changeQuantity);
            history.setAfterQuantity(afterQuantity);
        }

        if (lockChangeQuantity != 0) {
            history.setLockBeforeQuantity(lockBeforeQuantity);
            history.setLockChangeQuantity(lockChangeQuantity);
            history.setLockAfterQuantity(lockAfterQuantity);
        }

        if (constituteChangeQuantity != 0) {
            history.setConstituteBeforeQuantity(constituteBeforeQuantity);
            history.setConstituteChangeQuantity(constituteChangeQuantity);
            history.setConstituteAfterQuantity(constituteAfterQuantity);
        }

        this.inventoryHistoryService.save(history);
    }

}



















