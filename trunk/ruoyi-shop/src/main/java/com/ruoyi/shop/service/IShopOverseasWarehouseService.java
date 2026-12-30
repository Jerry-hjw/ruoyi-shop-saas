package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopOverseasWarehouse;
import com.ruoyi.shop.domain.ShopSuperWarehouse;
import com.ruoyi.shop.model.ShopWarehouseProductModel;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 商品海外仓管理Service接口
 *
 * @author ruoyi
 * @date 2021-04-16
 */
public interface IShopOverseasWarehouseService extends IService<ShopOverseasWarehouse> {

    ShopOverseasWarehouse getOneByProductId(Long productId);

    List<ShopWarehouseProductModel> getShopWarehouseProductList(Boolean isSortByPriceAsc, Boolean isSortBySales, Integer pageSize, Integer currentPage);

    Long getCountShopProductList();

    boolean updateShowPriceId(Long id, Long showPriceSkuId);

    boolean updateByProductId(ShopSuperWarehouse shopSuperWarehouse);

    @Transactional
    boolean addSale(Long id,Long count);
}
