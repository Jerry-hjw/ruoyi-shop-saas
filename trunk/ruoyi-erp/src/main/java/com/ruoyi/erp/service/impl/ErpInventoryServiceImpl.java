package com.ruoyi.erp.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.ruoyi.common.annotation.DLock;
import com.ruoyi.erp.common.constant.CacheKeyConstant;
import com.ruoyi.erp.common.enums.SourceTypeEnums;
import com.ruoyi.erp.common.enums.WarehouseProductsStatusEnum;
import com.ruoyi.erp.common.enums.WarehouseTypeEnum;
import com.ruoyi.model.domain.*;
import com.ruoyi.erp.form.ErpInventoryForm;
import com.ruoyi.erp.mapper.ErpInventoryMapper;
import com.ruoyi.model.ErpInventoryModel;
import com.ruoyi.erp.service.*;
import com.ruoyi.model.domain.*;
import org.apache.ibatis.annotations.Param;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * 库存Service业务层处理
 */
@Service
public class ErpInventoryServiceImpl extends ServiceImpl<ErpInventoryMapper, ErpInventory> implements IErpInventoryService {

    protected final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private IErpAreaService erpAreaService;
    @Autowired
    private IErpWarehouseService erpWarehouseService;
    @Autowired
    private IErpTakeAreaService erpTakeAreaService;
    @Autowired
    private IErpWarehouseAreaIntermService erpWarehouseAreaIntermService;
    @Autowired
    private IErpInventoryHistoryService erpInventoryHistoryService;
    @Autowired
    private IErpWarehouseProductsService erpWarehouseProductsService;
    @Autowired
    private IErpSubInventoryService erpSubInventoryService;
    @Override
    public List<ErpInventoryModel> selectList(ErpInventoryModel erpInventory) {

        List<ErpInventoryModel> list = baseMapper.selectInventoryList(erpInventory);

        if (CollectionUtils.isEmpty(list)) {
            return new ArrayList<>();
        }

        for (ErpInventoryModel model : list) {
            if (model.getSkuStockId() != null) {
                Map<String, Object> skuInfo = baseMapper.getInventorySkuPrice(model.getSkuStockId());
                if (!CollectionUtils.isEmpty(skuInfo)) {
                    model.setProductPrice((BigDecimal) skuInfo.get("price"));
                    model.setAgentPrice((BigDecimal) skuInfo.get("agent_price"));
                    model.setSecAgentPrice((BigDecimal) skuInfo.get("sec_agent_price"));
                    model.setRegionalAgentPrice((BigDecimal) skuInfo.get("regional_agent_price"));
                    model.setProvincialAgentPrice((BigDecimal) skuInfo.get("provincial_agent_price"));
                }
            }
            if (model.getCombineStock() != null && model.getCombineStock() > 0) {
                if (model.getUnitCost() != null) {
                    model.setSingleCostPrice(model.getUnitCost().divide(new BigDecimal(model.getCombineStock()), 2, RoundingMode.HALF_UP));
                }
            }
        }

        return list;
    }

    @Override
    public List<ErpInventoryModel> unSaleList(ErpInventoryModel erpInventory) {
        List<ErpInventoryModel> list = baseMapper.unSaleInventoryList(erpInventory.getCreateBeginTime(), erpInventory.getCreateEndTime());
        if (CollectionUtils.isEmpty(list)) {
            return new ArrayList<>();
        }

        for (ErpInventoryModel model : list) {
            if (model.getSkuStockId() != null) {
                Map<String, Object> skuInfo = baseMapper.getInventorySkuPrice(model.getSkuStockId());
                if (!CollectionUtils.isEmpty(skuInfo)) {
                    model.setProductPrice((BigDecimal) skuInfo.get("price"));
                    model.setAgentPrice((BigDecimal) skuInfo.get("agent_price"));
                    model.setSecAgentPrice((BigDecimal) skuInfo.get("sec_agent_price"));
                    model.setRegionalAgentPrice((BigDecimal) skuInfo.get("regional_agent_price"));
                    model.setProvincialAgentPrice((BigDecimal) skuInfo.get("provincial_agent_price"));
                }
            }
            if (model.getCombineStock() != null && model.getCombineStock() > 0) {
                if (model.getUnitCost() != null) {
                    model.setSingleCostPrice(model.getUnitCost().divide(new BigDecimal(model.getCombineStock()), 2, RoundingMode.HALF_UP));
                }
            }
        }

        return list;
    }

    @Override
    public List<ErpInventory> getInventory(Long warehouseId, Long productId, Long skuStockId) {
        return baseMapper.getInventory(warehouseId, productId, skuStockId);
    }

    @Override
    public Long getInventoryByArea(String province, Long productId, Long skuStockId, Integer warehouseType) {
        ErpWarehouse warehouse;
        if (warehouseType.equals(WarehouseTypeEnum.OVERSEAS.getCode())) {
            ErpTakeArea erpTakeArea = erpTakeAreaService.getOne(new LambdaQueryWrapper<ErpTakeArea>().eq(ErpTakeArea::getName, province));
            ErpWarehouseAreaInterm warehouseAreaInterm = erpWarehouseAreaIntermService.getOne(new LambdaQueryWrapper<ErpWarehouseAreaInterm>()
                    .eq(ErpWarehouseAreaInterm::getTakeAreaId, erpTakeArea.getId())
                    .eq(ErpWarehouseAreaInterm::getIsMainWarehouse, 1));
            if (warehouseAreaInterm == null) {
                return 0L;
            }
            warehouse = erpWarehouseService.getById(warehouseAreaInterm.getWarehouseId());
        } else {
            //订单地区
            ErpArea area = erpAreaService.getOne(new LambdaQueryWrapper<ErpArea>().eq(ErpArea::getName, province));
            //订单仓库
            warehouse = erpWarehouseService.getByTypeAndAreaId(warehouseType, area.getId());
        }
        if (warehouse == null) {
            return -1L;
        }
        List<ErpInventory> erpInventoryList = baseMapper.getInventory(warehouse.getId(), productId, skuStockId);
        if (erpInventoryList.size() > 0) {
            return erpInventoryList.get(0).getSalesInventory().longValue();
        }
        return 0L;
    }

    @Override
    public Long getStockByProductIdAndWarehouseType(Long productId, Integer warehouseType) {
        Long stock = baseMapper.getStockByProductIdAndWarehouseType(productId, warehouseType);
        return stock == null ? 0 : stock;
    }

    @Override
    public Long getSaleStockByProductIdAndWarehouseType(Long productId, Integer warehouseType) {
        Long stock = baseMapper.getSaleStockByProductIdAndWarehouseType(productId, warehouseType);
        return stock == null ? 0 : stock;
    }

    @Override
    public Integer getSaleStock(Long warehouseId, Long productId, Long skuStockId) {
        LambdaQueryWrapper<ErpInventory> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ErpInventory::getWarehouseId, warehouseId);
        queryWrapper.eq(ErpInventory::getProductId, productId);
        if (skuStockId != null) {
            queryWrapper.eq(ErpInventory::getSkuStockId, skuStockId);
        }
        return this.getOne(queryWrapper).getSalesInventory();
    }

    @Override
    public Integer getAvailableStock(Long warehouseId, Long productId, Long skuStockId) {
        LambdaQueryWrapper<ErpInventory> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ErpInventory::getWarehouseId, warehouseId);
        queryWrapper.eq(ErpInventory::getProductId, productId);
        if (skuStockId != null) {
            queryWrapper.eq(ErpInventory::getSkuStockId, skuStockId);
        }
        return this.getOne(queryWrapper).getStockQuantity();
    }


    @Override
    public Long getErpInventoryStockBySkuId(Integer warehouseType, Long productId, Long skuId) {
        LambdaQueryWrapper<ErpInventory> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ErpInventory::getSkuStockId, skuId);
        long stock = 0L;
        List<ErpInventory> erpInventories;
        if (warehouseType.equals(WarehouseTypeEnum.OVERSEAS.getCode())) {
            erpInventories = this.getOverseasInventory(warehouseType, productId, skuId);
        } else {
            erpInventories = this.getInventoryByWarehouseType(warehouseType, productId, skuId);
        }
        for (ErpInventory erpInventory : erpInventories) {
            stock = stock + erpInventory.getSalesInventory().longValue();
        }
        return stock;
    }

    @Override
    public List<ErpInventory> getInventoryByWarehouseType(Integer warehouseType, Long productId, Long skuStockId) {
        return baseMapper.getInventoryByWarehouseType(warehouseType, productId, skuStockId);
    }

    @Override
    public Long overseasGetStock(Long id, Integer warehouseType) {
        Long stock = baseMapper.overseasGetStock(id, warehouseType);
        return stock == null ? 0 : stock;
    }

    @Override
    public List<ErpInventory> getOverseasInventory(Integer warehouseType, Long productId, Long skuId) {
        return baseMapper.getOverseasInventory(warehouseType, productId, skuId);
    }

    @Override
    public List<ErpInventoryModel> selectListForPos(ErpInventoryForm queryForm) {
        if (queryForm.getPageSize() != null && queryForm.getCurrentPage() != null) {
            PageHelper.startPage(queryForm.getCurrentPage(), queryForm.getPageSize());
        }
        ErpInventoryModel erpInventory = new ErpInventoryModel();
        erpInventory.setWarehouseId(queryForm.getWarehouseId());
        erpInventory.setUpdateItmeStr(queryForm.getUpdateTime());
        List<ErpInventoryModel> list = baseMapper.selectInventoryListForPos(erpInventory);


        if (CollectionUtils.isEmpty(list)) {
            return null;
        }

        for (ErpInventoryModel model : list) {
            if (model.getSkuStockId() != null) {
                Map<String, Object> skuInfo = baseMapper.getInventorySkuPrice(model.getSkuStockId());
                if (!CollectionUtils.isEmpty(skuInfo)) {
                    model.setProductPrice((BigDecimal) skuInfo.get("price"));
                    model.setAgentPrice((BigDecimal) skuInfo.get("agent_price"));
                    model.setSecAgentPrice((BigDecimal) skuInfo.get("sec_agent_price"));
                }
            }
        }

        return list;
    }

    /**
     * 保税仓出仓减库存，减冻结数量
     */
    @Override
    public void doStockOutForOrderShipped(Long orderId, List<Map<String, Object>> inventryList) {

        if (orderId == null || inventryList == null || inventryList.isEmpty()) {
            return;
        }
        logger.info("doStockOutForOrderShipped : " + orderId);
        Date now = new Date();
        LambdaQueryWrapper<ErpInventory> wrapper;
        Long qty;
        ErpInventory inventory;
        ErpInventoryHistory inventoryHistory;
        for (Map<String, Object> dataMap : inventryList) {

//			dataMap.put("productId", item.getProductId());
// 			dataMap.put("productSkuId", item.getProductSkuId());
// 			dataMap.put("qty", item.getProductQuantity());
// 			dataMap.put("warehouseId", item.getWarehouseId());

            qty = (Long) dataMap.get("qty");//出仓数量
            if (qty == null) {
                throw new RuntimeException("参数错误：Qty！ " + dataMap);
            }
            wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(ErpInventory::getWarehouseId, dataMap.get("warehouseId"));
            wrapper.eq(ErpInventory::getProductId, dataMap.get("productId"));
            if (dataMap.get("productSkuId") != null) {
                wrapper.eq(ErpInventory::getSkuStockId, dataMap.get("productSkuId"));
            } else {
                wrapper.isNull(ErpInventory::getSkuStockId);
            }
            inventory = this.getOne(wrapper);

            if (qty.intValue() > inventory.getLockQuantity()) {
                throw new RuntimeException("inventory error : out qty is " + qty.intValue() + " and inventory locked qty is " + inventory.getLockQuantity());
            }

            inventory.setLockQuantity(inventory.getLockQuantity() - qty.intValue());

            logger.info("outQty: " + qty + " updateInventoryForBondedOut : " + inventory);
            //更新库存记录冻结数量
            if (this.updateById(inventory)) {
                //插入库存变更流水
                inventoryHistory = new ErpInventoryHistory();
                inventoryHistory.setCreateTime(now);
                inventoryHistory.setWarehouseId(inventory.getWarehouseId());
                inventoryHistory.setProductId(inventory.getProductId());
                inventoryHistory.setSkuStockId(inventory.getSkuStockId());
                inventoryHistory.setUnitId(inventory.getUnitId());
                inventoryHistory.setSourceType(SourceTypeEnums.bondedOut.getCode());
                inventoryHistory.setSourceId(orderId);
                inventoryHistory.setRemark("保税仓出仓，订单编号：" + orderId);

                inventoryHistory.setLockChangeQuantity(qty.intValue());
                inventoryHistory.setLockBeforeQuantity(inventory.getLockQuantity() + qty.intValue());
                inventoryHistory.setLockAfterQuantity(inventory.getLockQuantity());

                erpInventoryHistoryService.save(inventoryHistory);

                //更新RFID 状态出为仓
                erpWarehouseProductsService.updateRfidStatusByShopOrderId(orderId, WarehouseProductsStatusEnum.OUT.getCode(), new Date());
            }

        }
    }

    @Override
    public Integer getSumStock(List<ErpWarehouse> warehouseList, Integer warehouseType, Long productId, Long skuStockId) {
        ErpInventory erpInventory;
        if (warehouseList != null && warehouseList.size() > 0) {
            erpInventory = baseMapper.getErpInventory(warehouseList, warehouseType, productId, skuStockId);
        } else {

            erpInventory = baseMapper.getErpInventoryById(warehouseType, productId, skuStockId);
        }
        if (erpInventory != null) {
            Integer stockQty = erpInventory.getStockQuantity() == null ? 0 : erpInventory.getStockQuantity();
            Integer lockQty = erpInventory.getLockQuantity() == null ? 0 : erpInventory.getLockQuantity();
            Integer constituteQty = erpInventory.getConstituteQuantity() == null ? 0 : erpInventory.getConstituteQuantity();
            return (stockQty + lockQty + constituteQty);
        } else {
            return 0;
        }


    }

    @Override
    public BigDecimal getUnitCost(Long productId, Integer warehouseType, Long skuId) {
        return baseMapper.getUnitCost(warehouseType, productId, skuId);
    }

    @Override
    public Long getStockByProductIdAndWarehouseTypeAndSkuId(Long productId, Integer warehouseType, Long skuId) {
        return baseMapper.getStockByProductIdAndWarehouseTypeAndSkuId(warehouseType, productId, skuId);
    }

    @Override
    @DLock(key = CacheKeyConstant.STOCK_LOCK)
    @Transactional(rollbackFor = Exception.class)
    public void saveAddSalesInventoryHistory(Long id, Integer salesInventory) {
        ErpInventory inventory = getById(id);
        if (inventory != null) {
            if (inventory.getStockQuantity() < salesInventory) {
                throw new RuntimeException("商品编号为：" + inventory.getProductId() + "的可用库存不足, 不能增加");
            }
            //库存流水
            erpInventoryHistoryService.saveAddSalesInventoryHistory(inventory, salesInventory);
            //减少可用库存
            inventory.setStockQuantity(inventory.getStockQuantity() - salesInventory);
            inventory.setLockQuantity(inventory.getLockQuantity() + salesInventory);
            if (inventory.getSalesInventory() == null) {
                inventory.setSalesInventory(0);
            }
            inventory.setSalesInventory(inventory.getSalesInventory() + salesInventory);
            updateById(inventory);

            //冻结相应rfid 返回这些rfid所属的商品信息
            //freezeRfidList(inventory, salesInventory);
            List<ErpWarehouseProducts> list = erpWarehouseProductsService.freezeRfidListTwo(inventory, salesInventory);

            Integer sales = 1;

            Map<Long, Integer> map = new HashMap<>();
            for (ErpWarehouseProducts erpWarehouseProducts : list) {
                map.merge(erpWarehouseProducts.getWarehouseSubId(), sales, Integer::sum);
            }
            for (Map.Entry<Long, Integer> entry : map.entrySet()) {
                Long key = entry.getKey();
                Integer value = entry.getValue();
                //标识为增加销售
                erpSubInventoryService.updateErpSubInventoryAndHistory(key, value, inventory.getWarehouseId(), inventory.getProductId(), inventory.getSkuStockId(), 1);
            }
        }
    }

    @Override
    @DLock(key = CacheKeyConstant.STOCK_LOCK)
    @Transactional(rollbackFor = Exception.class)
    public void saveReduceSalesInventory(Long id, Integer salesInventory) {
        ErpInventory inventory = getById(id);
        if (inventory != null) {
            if (inventory.getSalesInventory() == null) {
                inventory.setSalesInventory(0);
            }
            if (inventory.getSalesInventory() < Math.abs(salesInventory)) {
                throw new RuntimeException("商品编号为：" + inventory.getProductId() + "的现有销售库存不足, 不能减少");
            }
            //回退可用库存，出流水，解冻RFID为待销售
            erpInventoryHistoryService.saveReduceSalesInventory(inventory, salesInventory);
            //增加可用库存
            Integer absSalesInventory = Math.abs(salesInventory);
            inventory.setStockQuantity(inventory.getStockQuantity() + absSalesInventory);
            inventory.setLockQuantity(inventory.getLockQuantity() - absSalesInventory);
            inventory.setSalesInventory(inventory.getSalesInventory() - absSalesInventory);
            updateById(inventory);

            //解冻相应数量rfid
            List<ErpWarehouseProducts> list = erpWarehouseProductsService.thawRfidList(inventory, absSalesInventory);
            Integer sales = 1;

            Map<Long, Integer> map = new HashMap<>();
            for (ErpWarehouseProducts erpWarehouseProducts : list) {
                map.merge(erpWarehouseProducts.getWarehouseSubId(), sales, Integer::sum);
            }
            for (Map.Entry<Long, Integer> entry : map.entrySet()) {
                Long key = entry.getKey();
                Integer value = entry.getValue();
                erpSubInventoryService.updateErpSubInventoryAndHistory(key, value, inventory.getWarehouseId(), inventory.getProductId(), inventory.getSkuStockId(), 2);
            }
        }
    }

    @Override
    public Integer getOrderCountByWarehouseProductId(Long id) {
        return baseMapper.getOrderCountByWarehouseProductId(id);
    }

    @Override
    public List<ErpInventory> getInventoryByWarehouseId(Long warehouseId) {
        return baseMapper.getInventoryByWarehouseId(warehouseId);
    }
}
