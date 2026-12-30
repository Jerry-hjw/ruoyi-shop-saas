package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopBondedWarehouse;
import com.ruoyi.shop.domain.ShopSuperWarehouse;
import com.ruoyi.shop.model.ShopWarehouseProductModel;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 商品保税仓管理Service接口
 *
 * @author ruoyi
 * @date 2021-04-16
 */
public interface IShopBondedWarehouseService extends IService<ShopBondedWarehouse> {

    ShopBondedWarehouse getOneByProductId(Long productId);

    List<ShopWarehouseProductModel> getShopWarehouseProductList(Boolean isSortByPriceAsc, Boolean isSortBySales, Integer pageSize, Integer currentPage);

    Long getCountShopProductList();

    boolean updateShowPriceId(Long id,Long showPriceSkuId);

    boolean updateByProductId(ShopSuperWarehouse shopSuperWarehouse);

    @Transactional
    boolean addSale(Long id,Long count);

}
