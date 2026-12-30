package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.model.domain.ErpSubInventory;
import com.ruoyi.model.domain.ErpSubInventoryHistory;
import com.ruoyi.model.ErpSubInventoryHistoryModel;

import java.util.List;

/**
 * 子仓库 库存流水 service
 *
 * @author ruoyi
 * @date 2022-06-27
 */
public interface IErpSubInventoryHistoryService extends IService<ErpSubInventoryHistory> {

    List<ErpSubInventoryHistoryModel> selectList(ErpSubInventoryHistoryModel erpInventoryHistory);
    void saveAddSalesInventoryHistory(ErpSubInventory subInventory, Integer salesInventory);
    void saveReduceSalesInventory(ErpSubInventory subInventory, Integer salesInventory);

}
