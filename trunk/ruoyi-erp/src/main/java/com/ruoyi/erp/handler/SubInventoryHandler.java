package com.ruoyi.erp.handler;

import com.ruoyi.common.core.redis.CacheUtil;
import com.ruoyi.erp.common.constant.CacheKeyConstant;
import com.ruoyi.model.domain.ErpSubInventory;
import com.ruoyi.model.domain.ErpSubInventoryHistory;
import com.ruoyi.erp.service.IErpSubInventoryHistoryService;
import com.ruoyi.erp.service.IErpSubInventoryService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * 库存、库存流水相关 handler
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component
public class SubInventoryHandler extends Handler {

    private final Logger logger = LoggerFactory.getLogger(SubInventoryHandler.class);

    private final IErpSubInventoryService subInventoryService;
    private final IErpSubInventoryHistoryService subInventoryHistoryService;

    public ErpSubInventory updateSubInventoryAndCreateHistory(Long warehouseId, Long subWarehouseId, Long productId, Long skuStockId,
                                                              Integer sourceType, Long sourceId, String remark, Long unitId, Integer productType,
                                                              int changeQuantity, int lockChangeQuantity, int constituteChangeQuantity) {

        // ① 获取库存记录
        ErpSubInventory oldsubInventory = subInventoryService.getSubInventory(warehouseId, subWarehouseId, productId, skuStockId);
        if (oldsubInventory == null) {
            oldsubInventory = new ErpSubInventory(warehouseId, subWarehouseId, productId, skuStockId, unitId, productType);
            oldsubInventory.setId(null);
        }

        int beforeStockQuantity = oldsubInventory.getStockQuantity() == null ? 0 : oldsubInventory.getStockQuantity();
        int beforeLockStockQuantity = oldsubInventory.getLockQuantity() == null ? 0 : oldsubInventory.getLockQuantity();
        int beforeConstituteStockQuantity = oldsubInventory.getConstituteQuantity() == null ? 0 : oldsubInventory.getConstituteQuantity();
        // ② 更新库存记录

        updateInventory(oldsubInventory, changeQuantity, lockChangeQuantity, constituteChangeQuantity);
        // ③ 创建库存流水
        this.CreateInventoryHistory(warehouseId, subWarehouseId, productId, skuStockId, oldsubInventory.getUnitId(), sourceType, sourceId, remark,
                beforeStockQuantity, changeQuantity, oldsubInventory.getStockQuantity(),
                beforeLockStockQuantity, lockChangeQuantity, oldsubInventory.getLockQuantity(),
                beforeConstituteStockQuantity, constituteChangeQuantity, oldsubInventory.getConstituteQuantity()
        );
        return oldsubInventory;
    }

    private void updateInventory(ErpSubInventory inventory, int changeQuantity, int lockChangeQuantity, int constituteChangeQuantity) {
        try {
            CacheUtil.getLock(CacheKeyConstant.STOCK_LOCK);
            logger.info("加锁成功:" + CacheKeyConstant.STOCK_LOCK);
            int oldStockQuantity;
            int newStockQuantity;
            if (inventory.getStockQuantity() == null) {
                inventory.setStockQuantity(0);
            }
            if (inventory.getLockQuantity() == null) {
                inventory.setLockQuantity(0);
            }
            if (inventory.getConstituteQuantity() == null) {
                inventory.setConstituteQuantity(0);
            }
            if (changeQuantity != 0) {
                oldStockQuantity = inventory.getStockQuantity();
                newStockQuantity = oldStockQuantity + changeQuantity;
                if (newStockQuantity < 0) {
                    throw new RuntimeException("当前可用库存不足，无法进行该操作。inventoryID：" + inventory.getId() + "，修改库存数为：" + changeQuantity);
                }
                inventory.setStockQuantity(newStockQuantity);
            }
            if (lockChangeQuantity != 0) {
                oldStockQuantity = inventory.getLockQuantity();
                newStockQuantity = oldStockQuantity + lockChangeQuantity;
                if (newStockQuantity < 0) {
                    throw new RuntimeException("当前冻结库存不足，无法进行该操作。inventoryID：" + inventory.getId() + "，修改冻结库存数为：" + lockChangeQuantity);
                }
                inventory.setLockQuantity(newStockQuantity);
            }
            if (constituteChangeQuantity != 0) {
                oldStockQuantity = inventory.getConstituteQuantity();
                newStockQuantity = oldStockQuantity + constituteChangeQuantity;
                if (newStockQuantity < 0) {
                    throw new RuntimeException("当前套数库存不足，无法进行该操作。inventoryID：" + inventory.getId() + "，修改套装库存数为：" + constituteChangeQuantity);
                }
                inventory.setConstituteQuantity(newStockQuantity);
            }
            if (inventory.getId() == null) {
                subInventoryService.save(inventory);
            } else {
                subInventoryService.updateById(inventory);
            }

        } catch (Exception e) {
            logger.info(e.getMessage(), e);
        } finally {
            CacheUtil.unlock(CacheKeyConstant.STOCK_LOCK);
            logger.info("返回解锁:" + CacheKeyConstant.STOCK_LOCK);
        }
    }

    private void CreateInventoryHistory(Long warehouseId, Long subWarehouseId, Long productId, Long skuStockId,
                                        Long unitId, Integer sourceType, Long sourceId, String remark,
                                        int beforeQuantity, int changeQuantity, int afterQuantity,
                                        int lockBeforeQuantity, int lockChangeQuantity, int lockAfterQuantity,
                                        int constituteBeforeQuantity, int constituteChangeQuantity, int constituteAfterQuantity) {

        ErpSubInventoryHistory history = new ErpSubInventoryHistory();

        history.setCreateTime(new Date());
        history.setWarehouseId(warehouseId);
        history.setWarehouseSubId(subWarehouseId);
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

        this.subInventoryHistoryService.save(history);
    }
}



















