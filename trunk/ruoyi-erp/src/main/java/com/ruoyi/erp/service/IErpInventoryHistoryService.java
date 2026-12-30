package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.model.domain.ErpInventory;
import com.ruoyi.model.domain.ErpInventoryHistory;
import com.ruoyi.model.ErpInventoryHistoryModel;

import java.util.List;

/**
 * 库存历史（流水）Service接口
 *
 * @author ruoyi
 * @date 2021-04-13
 */
public interface IErpInventoryHistoryService extends IService<ErpInventoryHistory> {

    List<ErpInventoryHistoryModel> selectList(ErpInventoryHistoryModel erpInventoryHistory);

    /**
     * 入库前检查库存是否存在对应的数据
     *
     * @param warehouseId
     * @param productId
     * @param skuStockId
     * @return
     */
    List<ErpInventoryHistory> getInventoryHistory(Long warehouseId, Long productId, Long skuStockId);

    void saveAddSalesInventoryHistory(ErpInventory inventory, Integer salesInventory);

    void saveReduceSalesInventory(ErpInventory inventory, Integer salesInventory);
}
