package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.model.domain.ErpInventoryWarehouseType;
import com.ruoyi.model.InventoryWarehouseTypeProductModel;

import java.util.List;
import java.util.Map;

/**
 * InventoryWarehouseTypeService接口
 *
 * @author ruoyi
 * @date 2021-05-07
 */
public interface IErpInventoryWarehouseTypeService extends IService<ErpInventoryWarehouseType> {

    List<ErpInventoryWarehouseType> getInventoryWarehouseType(Integer warehouseType, Long productId, Long skuStockId);

    Map<String, Object> findInventoryWarehouseType(
            InventoryWarehouseTypeProductModel productModel);

    Map<String, Object> findInventoryWarehouseTypeProduct(
            InventoryWarehouseTypeProductModel productModel);

    ErpInventoryWarehouseType getOne(Integer warehouseType, Long productId, Long skuStockId);
}
