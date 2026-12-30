package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopChangeProductPriceHistory;

import java.util.List;

/**
 * 调价单历史Service接口
 *
 * @author ruoyi
 * @date 2022-02-17
 */
public interface IShopChangeProductPriceHistoryService extends IService<ShopChangeProductPriceHistory> {

    List<ShopChangeProductPriceHistory> showShopChangeProductPriceHistory(ShopChangeProductPriceHistory shopChangeProductPriceHistory);

    ShopChangeProductPriceHistory getOneNewestByProduct(Long productId,Long skuId,Integer warehouseType);

    Boolean getProductChangePriceWhether(Long productId,Long skuId,Integer warehouseType);

    List<ShopChangeProductPriceHistory> getHistoryList(Long productID);
}
