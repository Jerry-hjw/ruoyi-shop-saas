package com.ruoyi.shop.handler;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.erp.service.IErpInventoryService;
import com.ruoyi.erp.service.IErpWarehouseService;
import com.ruoyi.model.domain.ErpInventory;
import com.ruoyi.model.domain.ErpWarehouse;
import com.ruoyi.shop.domain.ShopProduct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * 商品调价 handler
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component
public class ChangeProductPriceHandler extends Handler {

//    private final Logger logger = LoggerFactory.getLogger(ChangeProductPriceHandler.class);

    private final IErpInventoryService inventoryService;
    private final IErpWarehouseService warehouseService;
//    private final IShopChangeProductPriceService shopChangeProductPriceService;
//    private final ShopProductMapper shopProductMapper;

    @Value("${common.shopType}")
    protected String shopType;

    public InventoryCostAndQty getUnitCostAndStock(Integer warehouseType, Long productId, Long skuId) {
        List<ErpWarehouse> erpwarehouseList = this.warehouseService.list(new LambdaQueryWrapper<ErpWarehouse>().eq(ErpWarehouse::getType, warehouseType).eq(ErpWarehouse::getStatus, 1));
        List<Long> warehouseList=new ArrayList<>();
        for (ErpWarehouse erpWarehouse : erpwarehouseList) {
            warehouseList.add(erpWarehouse.getId());
        }
        return this.getUnitCostAndStock(warehouseList, productId, skuId);
    }

//    public BigDecimal getUnitCost(List<Long> warehouseList, Long productId, Long skuId) {
//        return this.getUnitCost(warehouseList, productId, skuId);
//    }


//    public BigDecimal getUnitCost(List<Long> warehouseList, Map<String, ErpInventory> inventoryMap, Long productId, Long skuId) {
//        return this.getUnitCost(warehouseList, inventoryMap, productId, skuId);
//    }

//    public Integer getStock(List<ErpWarehouse> warehouseList, Long productId, Long skuId) {
//        return this.handleGetStock(warehouseList, productId, skuId);
//    }
//    /**
//     * 库存数
//     */
//    private Integer handleGetStock(List<ErpWarehouse> warehouseList, Long productId, Long skuId) {
//        if (warehouseList == null || warehouseList.size() == 0) {
//            return null;
//        }
//        int stock = 0;
//        int sum = 0;
//        for (ErpWarehouse warehouse : warehouseList) {
//            ErpInventory inventory;
//                if (skuId == null) {
//                    inventory = this.inventoryService.getOne(new LambdaQueryWrapper<ErpInventory>()
//                            .eq(ErpInventory::getWarehouseId, warehouse.getId())
//                            .eq(ErpInventory::getProductId, productId));
//                } else {
//                    inventory = this.inventoryService.getOne(new LambdaQueryWrapper<ErpInventory>()
//                            .eq(ErpInventory::getWarehouseId, warehouse.getId())
//                            .eq(ErpInventory::getProductId, productId)
//                            .eq(ErpInventory::getSkuStockId, skuId));
//                }
//            // map 只用于单规格
////                inventory = inventoryMap.get(this.getInventoryMapKey(warehouse.getId(), productId, null));
//            if (inventory==null) {
//                stock = 0;
//            }else {
//                Integer stockQuantity = inventory.getStockQuantity() == null ? 0 : inventory.getStockQuantity();
//                Integer lockQuantity = inventory.getLockQuantity() == null ? 0 : inventory.getLockQuantity();
//                Integer ConstituteQuantity = inventory.getConstituteQuantity() == null ? 0 : inventory.getConstituteQuantity();
//
//                stock = stockQuantity + lockQuantity + ConstituteQuantity;
//                System.out.println(warehouse.getName() +"   " +  inventory.getProductId() + " stockQuantity + lockQuantity + ConstituteQuantity  " +(stockQuantity + lockQuantity + ConstituteQuantity));
//
//            }
//            sum += stock;
//        }
//
//        return sum;
//    }


    /**
     * 成本价
     */
//    private BigDecimal handleGetUnitCost(List<ErpWarehouse> warehouseList, Map<String, ErpInventory> inventoryMap, Long productId, Long skuId) {
//        if (warehouseList == null || warehouseList.size() == 0) {
//            return null;
//        }
//        BigDecimal unitCostTotal = BigDecimal.ZERO;
//        int hasInventoryNumber = 0;
//        for (ErpWarehouse warehouse : warehouseList) {
//            ErpInventory inventory;
//            if (inventoryMap == null) {
//                if (skuId == null) {
//                    inventory = this.inventoryService.getOne(new LambdaQueryWrapper<ErpInventory>()
//                            .eq(ErpInventory::getWarehouseId, warehouse.getId())
//                            .eq(ErpInventory::getProductId, productId));
//                } else {
//                    inventory = this.inventoryService.getOne(new LambdaQueryWrapper<ErpInventory>()
//                            .eq(ErpInventory::getWarehouseId, warehouse.getId())
//                            .eq(ErpInventory::getProductId, productId)
//                            .eq(ErpInventory::getSkuStockId, skuId));
//                }
//            } else { // map 只用于单规格
//                inventory = inventoryMap.get(this.getInventoryMapKey(warehouse.getId(), productId, null));
//            }
//
//            if (inventory != null) {
//                hasInventoryNumber++;
//                unitCostTotal = (inventory.getUnitCost() == null ? BigDecimal.ZERO : inventory.getUnitCost()).add(unitCostTotal);
//            }
//        }
//        if (hasInventoryNumber > 0) {
//            return unitCostTotal.divide(new BigDecimal(hasInventoryNumber), 2, RoundingMode.HALF_UP);
//        } else {
//            return null;
//        }
//    }

    public InventoryCostAndQty getUnitCostAndStock(List<Long> warehouseList,  Long productId, Long skuId) {
        InventoryCostAndQty result=new InventoryCostAndQty();
        if (warehouseList == null || warehouseList.size() == 0) {
            return null;
        }
        LambdaQueryWrapper<ErpInventory> lqw=new LambdaQueryWrapper<ErpInventory>()
                .in(ErpInventory::getWarehouseId, warehouseList)
                .eq(ErpInventory::getProductId, productId);
        if (skuId != null) {
            lqw.eq(ErpInventory::getSkuStockId, skuId);
        }

        long totalQty = 0;
        long qty;
        int stockQuantity,lockQuantity,ConstituteQuantity;
        BigDecimal totalCost=BigDecimal.ZERO;
        List<ErpInventory> erpInventoryList=this.inventoryService.list(lqw);
        for (ErpInventory erpInventory : erpInventoryList) {
            stockQuantity= erpInventory.getStockQuantity() == null ? 0 : erpInventory.getStockQuantity();
            lockQuantity = erpInventory.getLockQuantity() == null ? 0 : erpInventory.getLockQuantity();
            ConstituteQuantity = erpInventory.getConstituteQuantity() == null ? 0 : erpInventory.getConstituteQuantity();
            qty = stockQuantity + lockQuantity + ConstituteQuantity;
            totalQty+=qty;
            totalCost=totalCost.add(erpInventory.getUnitCost().multiply(BigDecimal.valueOf(qty)));
        }

        if (totalQty > 0) {
            result.setQty(totalQty);
            result.setUnitCost(totalCost.divide(new BigDecimal(totalQty), 2, RoundingMode.HALF_UP));
        }
        return result;
    }

    public String getInventoryMapKey(Long warehouseId, Long productId, Long skuId) {
        String key;
        if (skuId == null) {
            key = warehouseId + "_" + productId + "_null";
        } else {
            key = warehouseId + "_" + productId + "_" + skuId;
        }
        return key;
    }


    public Boolean generateChangePriceOrder(ShopProduct product, BigDecimal exchangePercentage) {
        //计算新销售价
        Integer warehouseType = shopType.equals("DOMESTIC") ? 1 : 2;
        //shopProductMapper.getProductPrices(product.getId(),warehouseType,product.get)


       // shopChangeProductPriceService.

        return false;
    }
}
