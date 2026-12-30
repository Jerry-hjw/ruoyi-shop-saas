package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopSkuStock;
import com.ruoyi.shop.model.ShopSkuStockExample;
import com.ruoyi.shop.model.SkuStockERPModel;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * sku的库存Mapper接口
 *
 * @author ruoyi
 * @date 2020-12-22
 */
public interface ShopSkuStockMapper extends BaseMapper<com.ruoyi.shop.domain.ShopSkuStock> {

    int deleteByExample(ShopSkuStockExample example);

    List<ShopSkuStock> selectByExample(ShopSkuStockExample example);

    int updateByPrimaryKeySelective(ShopSkuStock record);

//    List<ShopSkuStock> searchShopSkuStockByProductId(@Param("id")Long id);

    List<SkuStockERPModel> erpList(@Param("productId") Long productId,@Param("keyword") String keyword);

    List<ShopSkuStock> erpListByProductWarehouseId(@Param("productWarehoustId") Long productWarehoustId,@Param("warehouseType") Integer warehouseType);

    List<ShopSkuStock> selectErpInventoryStuStocks(@Param("productId") Long productId,@Param("type") Integer type);

    List<ShopSkuStock> selectIsHasErpInventoryStuStocks(@Param("productId") Long productId);

    ShopSkuStock getBondedShowPriceByProductId(@Param("productId") Long productId);

    ShopSkuStock getDomesticShowPriceByProductId(@Param("productId") Long productId);

    ShopSkuStock getOverseasShowPriceByProductId(@Param("productId") Long productId);

    Integer selectErpSumStock(@Param("productId") Long productId);

    List<Map<String,Object>> selectErpProduct(@Param("productId") Long productId,@Param("type") Integer type);

}
