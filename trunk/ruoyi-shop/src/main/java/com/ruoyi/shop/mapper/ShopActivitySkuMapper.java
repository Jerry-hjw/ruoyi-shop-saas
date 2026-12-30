package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.erp.form.ErpRfidForm;
import com.ruoyi.model.ProductRfidModel;
import com.ruoyi.shop.domain.ShopActivitySku;
import com.ruoyi.shop.model.ErpWarehouseStock;
import com.ruoyi.shop.model.activity.ProductDetailSkuModel;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 秒杀活动产品系列Mapper接口
 *
 * @author ruoyi
 * @date 2021-03-11
 */
public interface ShopActivitySkuMapper extends BaseMapper<ShopActivitySku> {

    List<ErpWarehouseStock> selectWarehouseData(@Param("skuId") Long skuId, @Param("type") Integer type);

    List<ErpWarehouseStock> selectWarehouseDataByProductId(@Param("productId") Long productId, @Param("type") Integer type);

    List<ErpWarehouseStock> selectExistenceWarehouseData(@Param("id") Long id);

    List<ErpWarehouseStock> selectExistenceSecondkillWarehouseData(@Param("id") Long id);

    void deleteSkuWarehouse(@Param("shopActivitySkus") List<ShopActivitySku> shopActivitySkus);

    List<Map<String,Object>> selectWarehouseType(@Param("productId") Long productId);

    List<ProductDetailSkuModel> getProductDetailSkuModel(@Param("activityProductId") Long activityProductId);

    List<ProductRfidModel> getRfidList(@Param("query") ErpRfidForm rfidForm);

    List<ErpWarehouseStock> selectWarehouseDataByProductIdNew(@Param("productId") Long productId, @Param("warehouseType") Integer warehouseType ,@Param("id")Integer id);
}
