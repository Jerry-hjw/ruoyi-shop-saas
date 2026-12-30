package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.model.domain.ErpSubInventory;
import com.ruoyi.erp.form.ErpInventoryForm;
import com.ruoyi.model.ErpSubInventoryModel;

import java.util.List;

/**
 * 【请填写功能名称】Service接口
 *
 * @author ruoyi
 * @date 2022-06-27
 */
public interface IErpSubInventoryService extends IService<ErpSubInventory> {

    List<ErpSubInventoryModel> selectList(ErpSubInventoryModel erpInventory);

    List<ErpSubInventoryModel> selectListForPos(ErpInventoryForm queryForm);

    ErpSubInventory getSubInventory(Long warehouseId, Long warehouseSubId, Long productId, Long skuStockId);

    /**
     * 入库前检查库存是否存在对应的数据
     *
     * @param warehouseSubId
     * @param productId
     * @param skuStockId
     * @return
     */
    /*List<ErpSubInventory> getInventory(Long warehouseSubId, Long productId, Long skuStockId);*/


    Integer getAvailableStock(Long warehouseSubId, Long productId, Long skuStockId);

    ErpSubInventory getUnitCostAndStockQty(Long warehouseId, Long warehouseSubId, Long productId, Long skuStockId);
    void updateErpSubInventoryAndHistory(Long warehouseSubId, Integer sales, Long warehouseId, Long productId, Long skuStockId, int flag);
}
