package com.ruoyi.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.domain.ErpInventory;
import com.ruoyi.model.domain.ErpWarehouse;
import com.ruoyi.model.ErpInventoryModel;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;


/**
 * 库存Mapper接口
 *
 * @author ruoyi
 * @date 2021-04-13
 */
public interface ErpInventoryMapper extends BaseMapper<ErpInventory> {

    List<ErpInventoryModel> selectInventoryList(ErpInventoryModel erpInventory);

    List<ErpInventoryModel> unSaleInventoryList(@Param("createBeginTime") Date createBeginTime, @Param("createEndTime") Date createEndTime);

    List<ErpInventory> getInventory(@Param("warehouseId") Long warehouseId,
                                    @Param("productId") Long productId, @Param("skuStockId") Long skuStockId);

    List<ErpInventory> getInventoryByWarehouseId(Long warehouseId);

    Long getStockByProductIdAndWarehouseType(@Param("productId") Long productId, @Param("warehouseType") Integer warehouseType);

    Long getSaleStockByProductIdAndWarehouseType(@Param("productId") Long productId, @Param("warehouseType") Integer warehouseType);

    List<ErpInventory> getInventoryByWarehouseType(@Param("warehouseType") Integer warehouseType,
                                                   @Param("productId") Long productId, @Param("skuStockId") Long skuStockId);

    Long overseasGetStock(@Param("id") Long id, @Param("warehouseType") Integer warehouseType);

    List<ErpInventory> getOverseasInventory(@Param("warehouseType") Integer warehouseType, @Param("productId") Long productId, @Param("skuId") Long skuId);

//    @MapKey("name")
    Map<String, Object> getInventorySkuPrice(@Param("skuId") Long skuId);

    List<ErpInventoryModel> selectInventoryListForPos(ErpInventoryModel erpInventory);

    Integer getOrderCountByWarehouseProductId(@Param("id") Long id);

    ErpInventory getErpInventory(@Param("warehouseList") List<ErpWarehouse> warehouseList, @Param("warehouseType") Integer warehouseType, @Param("productId") Long productId, @Param("skuStockId") Long skuStockId);

    ErpInventory getErpInventoryById(@Param("warehouseType") Integer warehouseType, @Param("productId") Long productId, @Param("skuStockId") Long skuStockId);


    Long getStockByProductIdAndWarehouseTypeAndSkuId(@Param("warehouseType") Integer warehouseType, @Param("productId") Long productId, @Param("skuStockId") Long skuStockId);

    BigDecimal getUnitCost(@Param("warehouseType") Integer warehouseType, @Param("productId") Long productId, @Param("skuStockId") Long skuStockId);
}
