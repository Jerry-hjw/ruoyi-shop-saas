package com.ruoyi.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.domain.ErpInventoryWarehouseType;
import com.ruoyi.model.InventoryWarehouseTypeProductModel;
import org.apache.ibatis.annotations.Param;

import java.util.List;


/**
 * InventoryWarehouseTypeMapper接口
 *
 * @author ruoyi
 * @date 2021-05-07
 */
public interface ErpInventoryWarehouseTypeMapper extends BaseMapper<ErpInventoryWarehouseType> {

    List<ErpInventoryWarehouseType> getInventoryWarehouseType(@Param("warehouseType") Integer warehouseType,
                                                              @Param("productId") Long productId, @Param("skuStockId") Long skuStockId);

    List<InventoryWarehouseTypeProductModel> getInventoryWarehouseTypeByPage(
            InventoryWarehouseTypeProductModel inventoryWarehouseTypeProductModel);

    List<InventoryWarehouseTypeProductModel> selectInventoryWarehouseTypeProduct(
            InventoryWarehouseTypeProductModel queryModel);

    int getRowNumInventoryWarehouseType(InventoryWarehouseTypeProductModel queryModel);
}
