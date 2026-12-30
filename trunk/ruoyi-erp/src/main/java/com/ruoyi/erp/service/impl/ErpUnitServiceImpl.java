package com.ruoyi.erp.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.model.domain.ErpUnit;
import com.ruoyi.erp.mapper.ErpUnitMapper;
import com.ruoyi.erp.service.IErpInventoryService;
import com.ruoyi.erp.service.IErpUnitService;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 计量单位Service业务层处理
 *
 * @author ruoyi
 * @date 2021-04-08
 */
@Service
public class ErpUnitServiceImpl extends ServiceImpl<ErpUnitMapper, ErpUnit> implements IErpUnitService {


    @Autowired
    private IErpInventoryService inventoryService;

    @Override
    public Map<Long, String> getAllUnitList() {

        Map<Long, String> unitMap = new HashMap<>();

        LambdaQueryWrapper<ErpUnit> queryWrapper = new LambdaQueryWrapper<>();

        List<ErpUnit> unitList = baseMapper.selectList(queryWrapper);

        if (CollectionUtils.isEmpty(unitList)) {
            return unitMap;
        }

        for (ErpUnit unit : unitList) {
            unitMap.put(unit.getId(), unit.getName());
        }
        return unitMap;
    }

////    @Override
////    @Transactional(rollbackFor = Exception.class)
////    public Boolean doOperate() {
////        List<ErpCountPurchaseDtlModel> models = baseMapper.countPurchaseDtl();
////        ErpInventory inventory;
////        long warehouseID = ErpPurchaseOrderServiceImpl.getDefaultWarehouseID(WarehouseTypeEnum.OVERSEAS.getCode());
////        for (ErpCountPurchaseDtlModel model : models) {
////            inventory = getInventory(warehouseID, model.getProductId(), model.getSkuStockId());
////            if (inventory == null) {
////                inventory = new ErpInventory(warehouseID, model.getProductId(), model.getSkuStockId(), model.getUnitId(), model.getProductType());
////            }
////            if (inventory.getPurchaseQuantity() != model.getPurWithoutDeliQry()) {
////                inventory.setPurchaseQuantity(model.getPurWithoutDeliQry());
////                log.debug("Product ID:" + inventory.getProductId() + " PurchaseQty error Inventory:" + inventory.getPurchaseQuantity() + " Cal:" + model.getPurWithoutDeliQry());
////            }
////            if (inventory.getDeliveryQuantity().intValue() != model.getSumDeliveryQuantity().intValue()) {
////                inventory.setDeliveryQuantity(model.getSumDeliveryQuantity());
////                log.debug("Product ID:" + inventory.getProductId() + " DeliQty error Inventory:" + inventory.getDeliveryQuantity() + " Cal:" + model.getSumDeliveryQuantity());
////            }
////
////            if (inventory.getId() == null) {
////                inventoryService.save(inventory);
////            } else {
////                inventoryService.updateById(inventory);
////            }
////        }
////        return true;
////    }
//
//    private ErpInventory getInventory(Long warehouseId, Long productId, Long skuStockId) {
//        LambdaQueryWrapper<ErpInventory> lqw = new LambdaQueryWrapper<>();
//        lqw.eq(ErpInventory::getWarehouseId, warehouseId);
//        lqw.eq(ErpInventory::getProductId, productId);
//        if (skuStockId != null) {
//            lqw.eq(ErpInventory::getSkuStockId, skuStockId);
//        }
//        return this.inventoryService.getOne(lqw);
//    }



}