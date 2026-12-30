package com.ruoyi.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.domain.ErpStockIn;
import com.ruoyi.model.StockInPosModel;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

/**
 * 【请填写功能名称】Mapper接口
 *
 * @author ruoyi
 * @date 2021-04-09
 */
public interface ErpStockInMapper extends BaseMapper<ErpStockIn> {

    int updateOverseasWarehouseStatus(@Param("productId") Long productId, @Param("status") Integer status);

    int updateBondedWarehouseStatus(@Param("productId") Long productId, @Param("status") Integer status);

    int updateDomesticWarehouseStatus(@Param("productId") Long productId, @Param("status") Integer status);

    int updateSkuStockStatus(@Param("skuStockId") Long skuStockId, @Param("status") Integer status);

    BigDecimal getOverseasWarehousePrice(@Param("productId") Long productId);

    BigDecimal getBondedWarehousePrice(@Param("productId") Long productId);

    BigDecimal getDomesticWarehousePrice(@Param("productId") Long productId);

    BigDecimal getSkuStockPrice(@Param("productId") Long productId, @Param("skuStockId") Long skuStockId);

    int updateShopProductStatus(@Param("productId") Long productId, @Param("status") Integer status);

    int updateShopOrderReturnApplyStatus(@Param("orderSn") String orderSn, @Param("status") Integer status);

    int checkHaveOrderReturnApplyRecord(@Param("takeDeliveryId") Long takeDeliveryId);

    List<StockInPosModel> selectListForPos(@Param("inType") Integer inType, @Param("inTypeList") List<Integer> inTypeList,
                                           @Param("stockInId") Long stockInId,
                                           @Param("status") Integer status, @Param("approveTimeBegin") String approveTimeBegin,
                                           @Param("approveTimeEnd") String approveTimeEnd, @Param("warehouseId") Long warehouseId, @Param("warehouseSubId") Long warehouseSubId);
}
