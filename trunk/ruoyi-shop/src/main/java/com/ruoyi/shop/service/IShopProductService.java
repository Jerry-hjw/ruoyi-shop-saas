package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.model.ErpB2bPurchaseOrderDetailModel;
import com.ruoyi.model.StockInModel;
import com.ruoyi.shop.domain.ShopProduct;
import com.ruoyi.shop.domain.ShopSuperWarehouse;
import com.ruoyi.shop.form.ShopProductForm;
import com.ruoyi.shop.form.SupplierCompareForm;
import com.ruoyi.shop.model.*;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 商品信息Service接口
 *
 * @author ruoyi
 * @date 2020-12-22
 */
public interface IShopProductService extends IService<ShopProduct> {

//    List<ShopProduct> getProductList(H5ProductQueryForm queryForm);
//    int countProductList(H5ProductQueryForm queryForm);

//    List<ShopProduct> getProductListByBrandId(Long brandId);

    List<ShopProduct> getShopProductDetail(String productName);

    /**
     * 创建商品
     */
    @Transactional(isolation = Isolation.DEFAULT,propagation = Propagation.REQUIRED)
    int create(ShopProductModel model,Integer productType);

    /**
     * 根据商品编号获取更新信息
     */
    ShopProductResult getUpdateInfo(Long id,Integer productType);

    /**
     * 更新商品
     */
    @Transactional
    int updateOne(Long id, ShopProductModel model,Integer productType);

    /**
     * 分页查询商品
     */
    List<ShopProductSearchModel> search(ShopProductQueryParam productQueryParam);

    List<ProductExportModel> getExProductModel(ShopProductQueryParam productQueryParam);

    @Transactional
    boolean updateDeleteStatus(List<Long> ids,Integer deleteStatus);

    @Transactional
    boolean updatePublishStatus(List<Long> ids,Integer publishStatus);

    @Transactional
    boolean updateNewStatus(List<Long> ids,Integer newStatus);

    @Transactional
    boolean updateRecommendStatus(List<Long> ids,Integer recommendStatus);

//    List<ShopProduct> getNewProductList(Integer pageSize,Integer currentPage,Long parentId);

    List<ShopProduct> getRecommendList(Integer pageSize,Integer currentPage,Long parentId);

//    List<ShopProduct> getListByRfid(String[] rfid);
    /**
     * 警戒庫存 list
     */
    List<ShopProductInventoryWarnModel> getProductInventoryWarnList (ShopProductInventoryWarnModel queryParams);

//    TableDataInfo getProductListByWarehouseTypeAndForm (ShopProductForm queryParams);

    TableDataInfo getProductListByWarehouseTypeAndFormNew (ShopProductForm queryParams);

//    ShopProductChangePriceModel getProductOtherInfo(Long productId, Long skuId, Integer warehouseType);
//
//    /**
//     * 收藏商品 List
//     */
//    List<ShopMemberCollection> getProductCollectionList(Long memberId, Integer type, Integer currentPage, Integer pageSize);

    /**
     * 收藏商品 total
     */
//    Integer getProductCollectionListTotal(Long memberId, Integer type);

    /**
     * 通过商品名称,仓库ID,和商品类型获取商品列表信息
     */
    TableDataInfo getSinglProductModelList(String name, Integer warehouseType, Integer productType,String belongWarehouse);

    /**
     * 通过商品名称,仓库ID,和商品类型获取商品列表信息
     */
    SinglProductSkuModel getSinglProductDetail(Long id);

    SinglProductSkuModel getWarehouseTypeSingleProductDetail(Long id, Integer warehouseType);

    //查询全部商品
    TableDataInfo getSinglProductModelList2(String name, Integer warehouseType, Integer productType);

    //获取商品仓库信息
    ShopSuperWarehouse getShopSuperWarehouse(Long productId,Integer warehouseType);

    @Transactional
    boolean updateWarehouseById(ShopSuperWarehouse shopSuperWarehouse,Integer warehouseType);

    @Transactional
    boolean addSale(Long id,Long count);

    boolean updateShowSkuPrice(Long id, Integer warehouseType);

//    Integer getWarnStocks();

    TableDataInfo getProductListByPos(Integer pageSize, Integer currentPage,String posUpdateTime) throws Exception;

    void updateProductPrice(Long id);

    void createStockIn(StockInModel stockInModel);

    List<CombinProductWpModel> getWpModel(Date assemblyOrDisassemblyTime, Integer currentPage,Integer pageSize);

    Integer getWpModelCount(Date assemblyOrDisassemblyTime);

    void syncShopWarehouse(ShopProduct shopProduct, Integer code);

    List<ShopProduct> getListBySn(String productSn);

    void createB2bProduct(ErpB2bPurchaseOrderDetailModel detailModel, Integer warehouseType, Long formPlatformId);

    AjaxResult rebuildProductCode(Long ids);

    TableDataInfo getProductModelList(ShopProductQueryParam shopProductQueryParam);

    PurchaseOrderProductInfoModel getProductDetailByProductIdAndWarehouseType(Long id, Integer warehouseType);

    PurchaseOrderProductDetailModel getProductInfo(PurchaseOrderProductDetailModel queryForm);

    TableDataInfo getSupplierCompareProductList(ShopProductForm queryForm);

    SupplierCompareModel getSupplierCompareProductDetail(SupplierCompareForm queryParams);

    List<ShopProductChangePriceFinalModel> getCombinProductList(ShopProductForm queryForm);
    List<Map<String,Object>> selectActivityProduct(Long activityId);

    List<Map<String,Object>> selectExistenceActivitySku(Long id);


    /**
     * 获取所有非套装，参与自动改价，剔除锚定币种为当前平台的币种并且属于['HKD','CNY','EUR','USD']
     * @param warehouseType
     * @return
     */
    List<ShopChangeExchangeTaskModel>  getProductPrices(Integer currenPage,Integer pageSize,Integer warehouseType,List<String> currencyList);

    Integer  getProductPricesCount(Integer warehouseType,List<String> currencyList);


    BigDecimal getUnitCost(Integer warehouseType, Long productId, Long skuStockId);

    /**
     * 批量更新商品汇率
     * @param productList
     */
    void batchUpdateRateByCurrency(List<Long> productList);


    void batchUpdateRateByChangeProductPriceId(Long changeProductPriceId);


   /* @Transactional(rollbackFor = Exception.class)
    void productChangePrice(Long id, String exchangeRateHkd, String exchangeRateUsd, String exchangeRateEur, String exchangeRateCny);*/
}
