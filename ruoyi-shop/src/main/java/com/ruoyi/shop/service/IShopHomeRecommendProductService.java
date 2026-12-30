package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.shop.domain.ShopHomeRecommendProduct;

import java.util.List;

/**
 * 人气推荐商品Service接口
 *
 * @author ruoyi
 * @date 2021-03-03
 */
public interface IShopHomeRecommendProductService extends IService<ShopHomeRecommendProduct> {
    List<Long> getRecommendProduct();

    void deleteByProductId(Long id);

    List<ShopHomeRecommendProduct> getRecommendProductByProductId(Long id);

    TableDataInfo getRecommendList(Integer pageSize, Integer currentPage);
}
