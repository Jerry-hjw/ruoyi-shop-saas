package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.model.domain.ErpInventory;
import com.ruoyi.model.domain.ErpWarehouse;
import com.ruoyi.erp.form.ErpInventoryForm;
import com.ruoyi.model.ErpInventoryModel;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 库存Service接口
 *
 * @author ruoyi
 * @date 2021-04-13
 */
public interface IErpInventoryService extends IService<ErpInventory> {

    List<ErpInventoryModel> selectList(ErpInventoryModel erpInventory);

    List<ErpInventoryModel> unSaleList(ErpInventoryModel erpInventory);

    Long getErpInventoryStockBySkuId(Integer warehouseType, Long productId, Long skuId);

    /**
     * 入库前检查库存是否存在对应的数据
     *
     * @param warehouseId
     * @param productId
     * @param skuStockId
     * @return
     */
    List<ErpInventory> getInventory(Long warehouseId, Long productId, Long skuStockId);

    /**
     * 通过地址获取仓库数量
     *
     * @param province
     * @param productId
     * @param skuStockId
     * @return
     */
    Long getInventoryByArea(String province, Long productId, Long skuStockId, Integer warehouseType);

    /**
     * 通过productId和仓库类型获取库存总量
     */
    Long getStockByProductIdAndWarehouseType(Long productId, Integer warehouseType);

    /**
     * 通过productId和仓库类型获取库存总量
     */
    Long getSaleStockByProductIdAndWarehouseType(Long productId, Integer warehouseType);

    Integer getSaleStock(Long warehouseId, Long productId, Long skuStockId);

    Integer getAvailableStock(Long warehouseId, Long productId, Long skuStockId);

    List<ErpInventory> getInventoryByWarehouseType(Integer warehouseType, Long productId, Long skuStockId);

    /**
     * 海外仓获取库存总量
     */
    Long overseasGetStock(Long id, Integer warehouseType);

    List<ErpInventory> getOverseasInventory(Integer warehouseType, Long productId, Long skuId);

    List<ErpInventoryModel> selectListForPos(ErpInventoryForm queryForm);

    /**
     * 用于保税仓出仓扣冻结库存，并将对应的RFID 状态更新为已出仓
     *
     * @param inventryList
     */
    void doStockOutForOrderShipped(Long orderId, List<Map<String, Object>> inventryList);

    Integer getSumStock(List<ErpWarehouse> warehouseList, Integer warehouseType, Long productId, Long skuStockId);

    BigDecimal getUnitCost(Long productId, Integer warehouseType, Long skuId);

    Long getStockByProductIdAndWarehouseTypeAndSkuId(Long productId, Integer warehouseType, Long skuId);
    void saveAddSalesInventoryHistory(Long id, Integer salesInventory);
    void saveReduceSalesInventory(Long id, Integer salesInventory);

    Integer getOrderCountByWarehouseProductId(Long id);
    //ErpInventory getSumStock();
    List<ErpInventory> getInventoryByWarehouseId(Long warehouseId);

}
