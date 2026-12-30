package com.ruoyi.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.ShopSkuStockModel;
import com.ruoyi.model.domain.ErpSubInventory;
import com.ruoyi.model.ErpSubInventoryModel;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 【请填写功能名称】Mapper接口
 *
 * @author ruoyi
 * @date 2022-06-27
 */
public interface ErpSubInventoryMapper extends BaseMapper<ErpSubInventory> {

    List<ErpSubInventoryModel> selectInventoryList(ErpSubInventoryModel erpInventory);

    List<ErpSubInventoryModel> getSubInventoryList(ErpSubInventoryModel erpInventory);

    ShopSkuStockModel getSubInventorySkuPrice(@Param("skuId") Long skuId);

    List<ErpSubInventoryModel> selectInventoryListForPos(ErpSubInventoryModel erpSubInventoryModel);

    ErpSubInventory getUnitCostAndStockQty(@Param("warehouseId") Long warehouseId, @Param("warehouseSubId") Long warehouseSubId, @Param("productId") Long productId, @Param("skuStockId") Long skuStockId);
}
