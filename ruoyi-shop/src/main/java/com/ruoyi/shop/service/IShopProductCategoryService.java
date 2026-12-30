package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopProductCategory;
import com.ruoyi.shop.model.ShopProductCategoryModel;
import com.ruoyi.shop.model.ShopProductCategoryWithChildrenItem;

import java.util.List;

/**
 * 商品分类Service接口
 *
 * @author ruoyi
 * @date 2020-12-14
 */
public interface IShopProductCategoryService extends IService<ShopProductCategory> {

    /**
     * 以层级形式获取商品分类
     */
    List<ShopProductCategoryWithChildrenItem> listWithChildren();

    ShopProductCategoryModel getProductCategoryModelById(Long id);

    /**
     * 获取app首页的商品分类
     */
    List<ShopProductCategory> getProductCateGoryByIndex();

    List<ShopProductCategory> geyListByKeywords(String keywords);

}
