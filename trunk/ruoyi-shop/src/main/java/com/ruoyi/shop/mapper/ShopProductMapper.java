package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopProduct;
import com.ruoyi.shop.domain.ShopSeckillActivityTimeProduct;
import com.ruoyi.shop.form.ShopProductForm;
import com.ruoyi.shop.form.SupplierCompareForm;
import com.ruoyi.shop.model.*;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 商品信息Mapper接口
 *
 * @author ruoyi
 * @date 2020-12-21
 */
public interface ShopProductMapper extends BaseMapper<ShopProduct> {

    long countByExample(ShopProductExample example);

    int deleteByExample(ShopProductExample example);

    int deleteByPrimaryKey(Long id);

    int insert(ShopProduct record);

    int insertSelective(ShopProduct record);

    int insertSelective4Single(ShopProduct record);

    List<ShopProduct> selectByExampleWithBLOBs(ShopProductExample example);

    List<ShopProduct> selectByExample(ShopProductExample example);

    ShopProduct selectByPrimaryKey(Long id);

    int updateByExampleSelective(@Param("record") ShopProduct record, @Param("example") ShopProductExample example);

    int updateByExampleWithBLOBs(@Param("record") ShopProduct record, @Param("example") ShopProductExample example);

    int updateByExample(@Param("record") ShopProduct record, @Param("example") ShopProductExample example);

    int updateByPrimaryKeySelective(ShopProduct record);

    int updateByPrimaryKeyWithBLOBs(ShopProduct record);

    int updateByPrimaryKey(ShopProduct record);

    /**
     * 获取商品编辑信息
     */
    ShopProductResult getUpdateInfo(@Param("id") Long id,@Param("projectName") String projectName);

    List<ShopProduct> selectRecommendProduct(@Param("parentId") Long parentId);

    List<Map<String,Object>> selectSeckillActivityTimeProduct(ShopSeckillActivityTimeProduct shopSeckillActivityTimeProduct);

    List<Map<String,Object>> selectExistenceSku(@Param("id") Long id);

    List<Map<String,Object>> selectActivityProduct(@Param("activityId") Long activityId);

    List<Map<String,Object>> selectExistenceActivitySku(@Param("id") Long id);

    List<ShopProductInventoryWarnModel> selectInventoryWarnList(ShopProductInventoryWarnModel queryParams);

    Integer countAllInventoryWarn();

    /**
     * 获取商品详情其规格库存
     */
    ShopProductSkuModel getSinglProductDetail(@Param("id") Long id);

    /**
     * 获取商品详情其规格库存
     */
    ShopProductSkuModel getWarehouseTypeSingleProductDetail(@Param("id") Long id, @Param("warehouseType") Integer warehouseType);

    int addSale(@Param("id") Long id,@Param("count") Long count);

    int updateShowSkuPrice(@Param("id") Long id, @Param("warehouseType") Integer warehouseType);

    List<ShopProductSearchModel> search(ShopProductQueryParam productQueryParam);

    List<ProductExportModel> getExProductModel(ShopProductQueryParam productQueryParam);

    List<ShopProduct> getShopProductDetail(@Param("productName") String productName);

    List<CombinProductWpModel> getWpModel(@Param("assemblyOrDisassemblyTime") Date assemblyOrDisassemblyTime,@Param("currentPage")Integer currentPage,@Param("pageSize")Integer pageSize);

    Integer getWpModelCount(@Param("assemblyOrDisassemblyTime") Date assemblyOrDisassemblyTime);

    List<ShopProductChangePriceModel> getWarehouseProductListNew(ShopProductForm queryParams);

    ShopProductChangePriceModel getProductDetail(@Param("productId")Long productId ,@Param("warehouseType")Integer warehouseType);

    PurchaseOrderProductDetailModel getProductDetailById(@Param("productId") Long productId, @Param("warehouseType")Integer warehouseType,@Param("productSkuId") Long productSkuId);

    List<ShopProductChangePriceModel> getProductList(ShopProductForm queryParams);

    SupplierCompareModel getSupplierCompareProductDetail(SupplierCompareForm queryParams);

    SupplierCompareModel getErpInventor(@Param("productId")Long productId, @Param("warehouseType")Integer warehouseType, @Param("skuStockId")Long skuStockId);

    ShopProductCombinRemovableModel getProduct(@Param("productId") Long productId, @Param("warehouseType")Integer warehouseType);

    List<QuotationModel> getQuotationList(SupplierCompareForm queryParams);

    Integer getProductActivityQty(@Param("productId") Long productId, @Param("skuId") Long skuId, @Param("warehouseType") Integer warehouseType);

    List<ShopChangeExchangeTaskModel> getProductPrices(@Param("currenPage")Integer currenPage,@Param("pageSize")Integer pageSize,@Param("warehouseType") Integer warehouseType, @Param("currencyList") List<String> currencyList);


    Integer getProductPricesCount(@Param("warehouseType")Integer warehouseType,@Param("currencyList")List<String> currencyList);

    void batchUpdateRateByCurrency(@Param("productList") List<Long> productList);

    void batchUpdateRateByChangeProductPriceId(@Param("changeProductPriceId") Long changeProductPriceId);

}
