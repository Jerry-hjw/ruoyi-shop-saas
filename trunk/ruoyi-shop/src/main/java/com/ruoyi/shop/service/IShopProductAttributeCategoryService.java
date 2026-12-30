package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopProductAttributeCategory;

/**
 * 产品属性分类Service接口
 *
 * @author ruoyi
 * @date 2020-12-23
 */
public interface IShopProductAttributeCategoryService extends IService<ShopProductAttributeCategory> {

    boolean addProductAttributeCategoryTypeNum(Integer type,Long id,Long num);
    ShopProductAttributeCategory getByName(String name);
}
