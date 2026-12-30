package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.shop.domain.ShopProductCategory;
import com.ruoyi.shop.mapper.ShopProductCategoryMapper;
import com.ruoyi.shop.model.ShopProductCategoryModel;
import com.ruoyi.shop.model.ShopProductCategoryWithChildrenItem;
import com.ruoyi.shop.service.IShopProductCategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 商品分类Service业务层处理
 *
 * @author ruoyi
 * @date 2020-12-14
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class ShopProductCategoryServiceImpl extends ServiceImpl<ShopProductCategoryMapper, ShopProductCategory> implements IShopProductCategoryService {


    @Override
    public List<ShopProductCategoryWithChildrenItem> listWithChildren() {
        return baseMapper.listWithChildren();
    }

    @Override
    public ShopProductCategoryModel getProductCategoryModelById(Long id) {
        return this.baseMapper.getProductCategoryModelById(id);
    }

    @Override
    public List<ShopProductCategory> getProductCateGoryByIndex() {
        return baseMapper.getProductCateGoryByIndex();
    }

    @Override
    public List<ShopProductCategory> geyListByKeywords(String keywords) {
        LambdaQueryWrapper<ShopProductCategory> lqw = new LambdaQueryWrapper<>();
        lqw.like(ShopProductCategory::getKeywords, keywords);
        return super.list(lqw);
    }

//    @Override
//    public List<ShopProductCategoryModel> getList(ShopProductCategoryModel shopProductCategoryModel) {
//        return shopProductCategoryMapper.getList(shopProductCategoryModel);
//    }
//
//    @Override
//    public boolean saveOne(ShopProductCategory shopProductCategory) {
//
//        return shopProductCategoryMapper.saveOne(shopProductCategory)==1;
//    }
}
