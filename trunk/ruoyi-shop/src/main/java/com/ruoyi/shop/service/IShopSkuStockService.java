package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopSkuStock;
import com.ruoyi.shop.model.NoSkuERPModel;
import com.ruoyi.shop.model.ShopSkuStockExample;
import com.ruoyi.shop.model.SkuStockERPModel;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * sku的库存Service接口
 *
 * @author ruoyi
 * @date 2020-12-22
 */
public interface IShopSkuStockService extends IService<ShopSkuStock> {

    /**
     * 批量更新商品库存信息
     */
    @Transactional
    boolean updateList(Long pid, List<ShopSkuStock> skuStockList);
    @Transactional
    boolean updateNoSpecList(Long pid, List<NoSkuERPModel> noSkuERPModelList);

//    List<ShopSkuStock> searchShopSkuStockByProductId(Long id);

    List<SkuStockERPModel> erpList(Long productId,String keyword);

    /**
     * 批量保存商品库存信息
     */
    @Transactional
    boolean saveList(Long productId,Long productWarehouseId,Integer warehouseType,List<ShopSkuStock> shopSkuStockList);

    List<ShopSkuStock> getListByProductWarehouseId(Long productWarehoustId,Integer warehouseType);

    List<ShopSkuStock> getErpInventoryStuStocks(Long productId,Integer type);

    List<ShopSkuStock> getErpInventoryStuStocks(Long productId);

    List<Map<String,Object>> getErpProduct(Long productId,Integer type);

    Integer getErpStock(Long productId);

    ShopSkuStock getSkuStock(Long productId, String spData);

    List<ShopSkuStock> getListByProductId(Long productId,Integer warehouseType);

    //获取默认价格
    BigDecimal getShowPriceByProductId(Long productId, Integer warehouseType,Integer franchiseeType) throws Exception;

    List<NoSkuERPModel> erpList(Long productId);

    BigDecimal setOriginalPrice(Long productId, Integer warehouseType, Integer franchiseeType);
    int deleteByExample(ShopSkuStockExample example);

    int updateByPrimaryKeySelective(ShopSkuStock record);
}
