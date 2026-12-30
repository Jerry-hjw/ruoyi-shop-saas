package com.ruoyi.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.domain.ErpInventoryHistory;
import com.ruoyi.model.ErpInventoryHistoryModel;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 库存历史（流水）Mapper接口
 *
 * @author ruoyi
 * @date 2021-04-13
 */
public interface ErpInventoryHistoryMapper extends BaseMapper<ErpInventoryHistory> {

    List<ErpInventoryHistoryModel> selectInventoryHistoryList(ErpInventoryHistoryModel erpInventoryHistory);

    List<ErpInventoryHistory> getInventoryHistory(@Param("warehouseId") Long warehouseId,
                                                  @Param("productId") Long productId, @Param("skuStockId") Long skuStockId);
}
