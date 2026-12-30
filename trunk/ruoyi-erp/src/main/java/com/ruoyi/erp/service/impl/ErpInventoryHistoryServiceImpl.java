package com.ruoyi.erp.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.erp.common.enums.SourceTypeEnums;
import com.ruoyi.model.domain.ErpInventory;
import com.ruoyi.model.domain.ErpInventoryHistory;
import com.ruoyi.erp.mapper.ErpInventoryHistoryMapper;
import com.ruoyi.model.ErpInventoryHistoryModel;
import com.ruoyi.erp.service.IErpInventoryHistoryService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.List;

/**
 * 库存历史（流水）Service业务层处理
 *
 * @author ruoyi
 * @date 2021-04-13
 */
@Service
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ErpInventoryHistoryServiceImpl extends ServiceImpl<ErpInventoryHistoryMapper, ErpInventoryHistory> implements IErpInventoryHistoryService {
    private static final Logger log = LoggerFactory.getLogger(ErpInventoryHistoryServiceImpl.class);
//    private final ErpInventoryHistoryMapper erpInventoryHistoryMapper;
//    private final IErpInventoryService erpInventoryService;
//    private final IErpWarehouseProductsService erpWarehouseProductsService;
//    private final RfidStatusLogTools rfidStatusLogTools;
//    private final ErpInventoryMapper erpInventoryMapper;
//    private final ErpSubInventoryMapper erpSubInventoryMapper;
//    private final ErpSubInventoryHistoryMapper erpSubInventoryHistoryMapper;
//    private final IErpSubInventoryService erpSubInventoryService;


    @Override
    public List<ErpInventoryHistoryModel> selectList(ErpInventoryHistoryModel erpInventoryHistory) {
        if (StringUtils.isNotBlank(erpInventoryHistory.getCreateTimeBegin())) {
            erpInventoryHistory.setCreateTimeBegin(erpInventoryHistory.getCreateTimeBegin() + " 00:00:00");
        }
        if (StringUtils.isNotBlank(erpInventoryHistory.getCreateTimeEnd())) {
            erpInventoryHistory.setCreateTimeEnd(erpInventoryHistory.getCreateTimeEnd() + " 23:59:59");
        }
        List<ErpInventoryHistoryModel> historyModelList = baseMapper.selectInventoryHistoryList(erpInventoryHistory);
        historyModelList.forEach(model -> {
            if (model.getCombineStock() != null && model.getCombineStock() > 0) {
                if (model.getUnitCost() != null) {
                    model.setSingleCostPrice(model.getUnitCost().divide(new BigDecimal(model.getCombineStock()), 2, RoundingMode.HALF_UP));
                }
            }
        });
        return historyModelList;
    }

    @Override
    public List<ErpInventoryHistory> getInventoryHistory(Long warehouseId, Long productId, Long skuStockId) {
        return baseMapper.getInventoryHistory(warehouseId, productId, skuStockId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveAddSalesInventoryHistory(ErpInventory inventory, Integer salesInventory) {
        ErpInventoryHistory inventoryHistory = new ErpInventoryHistory();
        inventoryHistory.setWarehouseId(inventory.getWarehouseId());
        inventoryHistory.setProductId(inventory.getProductId());
        inventoryHistory.setSkuStockId(inventory.getSkuStockId());
        inventoryHistory.setSourceType(SourceTypeEnums.ADD_SALES_INVENTORY.getCode());
        //变动前数量
        inventoryHistory.setBeforeQuantity(inventory.getStockQuantity());
        //变动数量
        inventoryHistory.setChangeQuantity(salesInventory);
        //冻结前数量
        inventoryHistory.setLockBeforeQuantity(inventory.getLockQuantity());
        //冻结变动数量
        inventoryHistory.setLockChangeQuantity(salesInventory);
        //变动后数量
        inventoryHistory.setAfterQuantity(inventory.getStockQuantity() - salesInventory);
        //冻结变动后数量
        inventoryHistory.setLockAfterQuantity(inventory.getLockQuantity() + salesInventory);
        inventoryHistory.setUnitId(inventory.getUnitId());
        inventoryHistory.setCreateTime(new Date());
        save(inventoryHistory);
    }

//    @DLock(key = __REDACTED_SECRET__)
//    private void updateErpSubInventoryAndHistory(Long warehouseSubId, Integer sales, Long warehouseId, Long productId, Long skuStockId, int flag) {
//
//        //检查子仓库是否存在此记录
//        ErpSubInventory subInventory = erpSubInventoryService.getSubInventory(warehouseId, warehouseSubId, productId, skuStockId);
//        if (flag == 1) {
//            if (subInventory.getStockQuantity()<sales){
//                log.error("产品："+productId+" 规格："+skuStockId+" 在仓库："+warehouseId+" 子仓库："+warehouseSubId+" 可用库存为"+subInventory.getStockQuantity());
//                log.error("产品："+productId+" 规格："+skuStockId+" 本次增加的可销售数为"+subInventory.getStockQuantity());
//                throw  new RuntimeException("系统错误，请和系统管理员联系！");
//            }
//            subInventory.setStockQuantity(subInventory.getStockQuantity() - sales);
//            subInventory.setLockQuantity(subInventory.getLockQuantity() + sales);
//            if (subInventory.getSalesInventory() == null) {
//                subInventory.setSalesInventory(0);
//            }
//            Integer qty = (subInventory.getSalesInventory() == null ? 0 : subInventory.getSalesInventory()) + sales;
//            subInventory.setSalesInventory(qty);
//            erpSubInventoryMapper.updateById(subInventory);
//
//            //子库存流水
//            ErpSubInventoryHistory inventoryHistory = new ErpSubInventoryHistory();
//            inventoryHistory.setWarehouseId(subInventory.getWarehouseId());
//            inventoryHistory.setWarehouseSubId(subInventory.getWarehouseSubId());
//            inventoryHistory.setProductId(subInventory.getProductId());
//            inventoryHistory.setSkuStockId(subInventory.getSkuStockId());
//
//            inventoryHistory.setSourceType(SourceTypeEnums.ADD_SALES_INVENTORY.getCode());
//            //变动前数量
//            inventoryHistory.setBeforeQuantity(subInventory.getStockQuantity() + sales);
//            //变动数量
//            inventoryHistory.setChangeQuantity(sales);
//            //冻结前数量
//            inventoryHistory.setLockBeforeQuantity(subInventory.getLockQuantity() - sales);
//            //冻结变动数量
//            inventoryHistory.setLockChangeQuantity(sales);
//            //变动后数量
//            inventoryHistory.setAfterQuantity(subInventory.getStockQuantity());
//            //冻结变动后数量
//            inventoryHistory.setLockAfterQuantity(subInventory.getLockQuantity());
//            inventoryHistory.setUnitId(subInventory.getUnitId());
//            inventoryHistory.setCreateTime(new Date());
//            erpSubInventoryHistoryMapper.insert(inventoryHistory);
//        } else {
//            //增加可用库存
//            Integer absSalesInventory = Math.abs(sales);
//            if (subInventory.getLockQuantity()<absSalesInventory){
//                log.error("产品："+productId+" 规格："+skuStockId+" 在仓库："+warehouseId+" 子仓库："+warehouseSubId+" 冻结库存为"+subInventory.getLockQuantity());
//                log.error("产品："+productId+" 规格："+skuStockId+" 本次减少的可销售数为"+absSalesInventory);
//                throw  new RuntimeException("系统错误，请和系统管理员联系！");
//            }
//            subInventory.setStockQuantity(subInventory.getStockQuantity() + absSalesInventory);
//            subInventory.setLockQuantity(subInventory.getLockQuantity() - absSalesInventory);
//
//            Integer qty = (subInventory.getSalesInventory() == null ? 0 : subInventory.getSalesInventory()) - absSalesInventory;
//            subInventory.setSalesInventory(qty <= 0 ? 0 : qty);
//            erpSubInventoryMapper.updateById(subInventory);
//            ErpSubInventoryHistory inventoryHistory = new ErpSubInventoryHistory();
//
//            inventoryHistory.setWarehouseId(subInventory.getWarehouseId());
//            inventoryHistory.setWarehouseSubId(subInventory.getWarehouseSubId());
//            inventoryHistory.setProductId(subInventory.getProductId());
//            inventoryHistory.setSkuStockId(subInventory.getSkuStockId());
//            inventoryHistory.setSourceType(SourceTypeEnums.REDUCE_SALES_INVENTORY.getCode());
//            //变动前数量
//            inventoryHistory.setBeforeQuantity(subInventory.getStockQuantity() - absSalesInventory);
//            //变动数量
//            inventoryHistory.setChangeQuantity(absSalesInventory);
//            //冻结前数量
//            inventoryHistory.setLockBeforeQuantity(subInventory.getLockQuantity() + absSalesInventory);
//            //冻结变动数量
//            inventoryHistory.setLockChangeQuantity(absSalesInventory);
//            //变动后数量
//            inventoryHistory.setAfterQuantity(subInventory.getStockQuantity());
//            //冻结变动后数量
//            inventoryHistory.setLockAfterQuantity(subInventory.getLockQuantity());
//            inventoryHistory.setUnitId(subInventory.getUnitId());
//            inventoryHistory.setCreateTime(new Date());
//
//            erpSubInventoryHistoryMapper.insert(inventoryHistory);
//
//        }
//
//
//    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveReduceSalesInventory(ErpInventory inventory, Integer salesInventory) {
        ErpInventoryHistory inventoryHistory = new ErpInventoryHistory();
        Integer absSalesInventory = Math.abs(salesInventory);
        inventoryHistory.setWarehouseId(inventory.getWarehouseId());
        inventoryHistory.setProductId(inventory.getProductId());
        inventoryHistory.setSkuStockId(inventory.getSkuStockId());
        inventoryHistory.setSourceType(SourceTypeEnums.REDUCE_SALES_INVENTORY.getCode());
        //变动前数量
        inventoryHistory.setBeforeQuantity(inventory.getStockQuantity());
        //变动数量
        inventoryHistory.setChangeQuantity(absSalesInventory);
        //冻结前数量
        inventoryHistory.setLockBeforeQuantity(inventory.getLockQuantity());
        //冻结变动数量
        inventoryHistory.setLockChangeQuantity(absSalesInventory);
        //变动后数量
        inventoryHistory.setAfterQuantity(inventory.getStockQuantity() + absSalesInventory);
        //冻结变动后数量
        inventoryHistory.setLockAfterQuantity(inventory.getLockQuantity() - absSalesInventory);
        inventoryHistory.setUnitId(inventory.getUnitId());
        inventoryHistory.setCreateTime(new Date());
        save(inventoryHistory);
    }

//	public void freezeRfidList(ErpInventory inventory, Integer salesInventory) {
//		try {
//			CacheUtil.getLock(CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
//			log.info("加锁成功:" + CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
//			Date now = new Date();
//			ErpWarehouseProducts erpWarehouseProducts = null;
//			List<ErpWarehouseProducts> warehouseProductsList = erpWarehouseProductsService.getByProductInfoStatusAndType(inventory.getWarehouseId(), inventory.getProductId()
//					, inventory.getSkuStockId(), WarehouseProductsStatusEnum.TO_SALE.getCode(), WarehouseProductTypeEnum.COMMON.getCode());
//			if (warehouseProductsList == null || warehouseProductsList.size() == 0) {
//				throw new RuntimeException("编号为：" + inventory.getProductId() + " 的商品找不到对应的RFID列表");
//			}
//			if (warehouseProductsList.size() < salesInventory) {
//				throw new RuntimeException("编号为：" + inventory.getProductId() + " 的商品待销售状态的RFID数量不足");
//			}
//			for (int i = 0; i < salesInventory; i++) {
//				erpWarehouseProducts = warehouseProductsList.get(i);
//				Long logId = this.rfidStatusLogTools.save(erpWarehouseProducts, "增加销售库存(原)", RfidStatusLogOperateTypeEnum.ADD_SALES_INVENTORY.getCode(), null);
//				erpWarehouseProducts.setStatus(WarehouseProductsStatusEnum.LOCKED.getCode());
//				erpWarehouseProducts.setUpdateTime(now);
//				erpWarehouseProductsService.updateById(erpWarehouseProducts);
//				this.rfidStatusLogTools.save(erpWarehouseProducts, "增加销售库存(新)", RfidStatusLogOperateTypeEnum.ADD_SALES_INVENTORY.getCode(), null, logId);
//			}
//
//		} catch (Exception e) {
//			log.info(e.getMessage(), e);
//		} finally {
//			CacheUtil.unlock(CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
//			log.info("返回解锁:" + CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
//
//		}
//	}

//    public List<ErpWarehouseProducts> freezeRfidListTwo(ErpInventory inventory, Integer salesInventory) {
//
//        List<ErpWarehouseProducts> list = new ArrayList<>();
//        try {
//            CacheUtil.getLock(CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
//            log.info("加锁成功:" + CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
//            Date now = new Date();
//            ErpWarehouseProducts erpWarehouseProducts;
//            List<ErpWarehouseProducts> warehouseProductsList = erpWarehouseProductsService.getByProductInfoStatusAndType(inventory.getWarehouseId(), inventory.getProductId()
//                    , inventory.getSkuStockId(), WarehouseProductsStatusEnum.TO_SALE.getCode(), WarehouseProductTypeEnum.COMMON.getCode());
//            if (warehouseProductsList == null || warehouseProductsList.size() == 0) {
//                throw new RuntimeException("编号为：" + inventory.getProductId() + " 的商品找不到对应的RFID列表");
//            }
//            if (warehouseProductsList.size() < salesInventory) {
//                throw new RuntimeException("编号为：" + inventory.getProductId() + " 的商品待销售状态的RFID数量不足");
//            }
//            for (int i = 0; i < salesInventory; i++) {
//                erpWarehouseProducts = warehouseProductsList.get(i);
//                Long logId = this.rfidStatusLogTools.save(erpWarehouseProducts, "增加销售库存(原)", RfidStatusLogOperateTypeEnum.ADD_SALES_INVENTORY.getCode(), null);
//                erpWarehouseProducts.setStatus(WarehouseProductsStatusEnum.LOCKED.getCode());
//                erpWarehouseProducts.setUpdateTime(now);
//                erpWarehouseProductsService.updateById(erpWarehouseProducts);
//                this.rfidStatusLogTools.save(erpWarehouseProducts, "增加销售库存(新)", RfidStatusLogOperateTypeEnum.ADD_SALES_INVENTORY.getCode(), null, logId);
//                list.add(erpWarehouseProducts);
//            }
//        } catch (Exception e) {
//            log.info(e.getMessage(), e);
//        } finally {
//            CacheUtil.unlock(CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
//            log.info("返回解锁:" + CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
//        }
//        return list;
//    }
//
//    private List<ErpWarehouseProducts> thawRfidList(ErpInventory inventory, Integer absSalesInventory) {
//        List<ErpWarehouseProducts> list = new ArrayList<>();
//        try {
//            CacheUtil.getLock(CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
//            log.info("加锁成功:" + CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
//            Date now = new Date();
//            ErpWarehouseProducts erpWarehouseProducts;
//            List<ErpWarehouseProducts> warehouseProductsList = this.getNoOrderList(inventory.getWarehouseId(), inventory.getProductId()
//                    , inventory.getSkuStockId(), WarehouseProductsStatusEnum.LOCKED.getCode(), WarehouseProductTypeEnum.COMMON.getCode());
//            if (warehouseProductsList == null || warehouseProductsList.size() == 0) {
//                throw new RuntimeException("编号为：" + inventory.getProductId() + " 的商品找不到对应的RFID列表");
//            }
//            if (warehouseProductsList.size() < absSalesInventory) {
//                throw new RuntimeException("编号为：" + inventory.getProductId() + " 的商品已冻结状态的RFID数量不足");
//            }
//
//            for (int i = 0; i < absSalesInventory; i++) {
//                erpWarehouseProducts = warehouseProductsList.get(i);
//                Long logId = this.rfidStatusLogTools.save(erpWarehouseProducts, "减少销售库存(原)", RfidStatusLogOperateTypeEnum.REDUCE_SALES_INVENTORY.getCode(), null);
//                erpWarehouseProducts.setStatus(WarehouseProductsStatusEnum.TO_SALE.getCode());
//                erpWarehouseProducts.setUpdateTime(now);
//                erpWarehouseProductsService.updateById(erpWarehouseProducts);
//                this.rfidStatusLogTools.save(erpWarehouseProducts, "减少销售库存(新)", RfidStatusLogOperateTypeEnum.REDUCE_SALES_INVENTORY.getCode(), null, logId);
//                list.add(erpWarehouseProducts);
//            }
//        } catch (Exception e) {
//            log.info(e.getMessage(), e);
//        } finally {
//            CacheUtil.unlock(CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
//            log.info("返回解锁:" + CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
//        }
//        return list;
//    }
//
//    public List<ErpWarehouseProducts> getNoOrderList(Long WarehouseId, Long productId, Long skuStockId, Integer status, Integer warehouseProductType) {
//        List<ErpWarehouseProducts> all = erpWarehouseProductsService.getByProductInfoStatusAndType(WarehouseId, productId, skuStockId, status, warehouseProductType);
//        List<ErpWarehouseProducts> list = new ArrayList<>();
//        for (ErpWarehouseProducts erpWarehouseProducts : all) {
//            if (erpInventoryMapper.getOrderCountByWarehouseProductId(erpWarehouseProducts.getId()) < 1) {
//                list.add(erpWarehouseProducts);
//            }
//        }
//        return list;
//    }
}
