package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.shop.common.enums.ProductAttributeCateType;
import com.ruoyi.shop.domain.ShopProductAttributeCategory;
import com.ruoyi.shop.mapper.ShopProductAttributeCategoryMapper;
import com.ruoyi.shop.service.IShopProductAttributeCategoryService;
import org.springframework.stereotype.Service;

/**
 * 产品属性分类Service业务层处理
 *
 * @author ruoyi
 * @date 2020-12-23
 */
@Service
public class ShopProductAttributeCategoryServiceImpl extends ServiceImpl<ShopProductAttributeCategoryMapper, ShopProductAttributeCategory> implements IShopProductAttributeCategoryService {

    @Override
    public boolean addProductAttributeCategoryTypeNum(Integer type, Long id, Long num) {
        ShopProductAttributeCategory shopProductAttributeCategory = this.getById(id);

        if (ProductAttributeCateType.ATTRIBUTE.getCode().equals(type)) {
            shopProductAttributeCategory.setAttributeCount(shopProductAttributeCategory.getAttributeCount() + num);

        } else if (ProductAttributeCateType.PARAM.getCode().equals(type)) {
            shopProductAttributeCategory.setAttributeCount(shopProductAttributeCategory.getParamCount() + num);
        }
        return this.updateById(shopProductAttributeCategory);
    }

    @Override
    public ShopProductAttributeCategory getByName(String name) {
        return this.getOne(new LambdaQueryWrapper<ShopProductAttributeCategory>()
                .eq(ShopProductAttributeCategory::getName, name));
    }
}
