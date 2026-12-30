package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopProductCategory;
import com.ruoyi.shop.model.ShopProductCategoryModel;
import com.ruoyi.shop.model.ShopProductCategoryWithChildrenItem;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 商品分类Mapper接口
 *
 * @author ruoyi
 * @date 2020-12-14
 */
public interface ShopProductCategoryMapper extends BaseMapper<ShopProductCategory> {
    /**
     * 获取商品分类及其子分类
     */
    List<ShopProductCategoryWithChildrenItem> listWithChildren();

//    List<ShopProductCategoryModel> getList(@Param("shopProductCategoryModel") ShopProductCategoryModel shopProductCategoryModel);
//
//    int saveOne(ShopProductCategory shopProductCategory);

    ShopProductCategoryModel getProductCategoryModelById(@Param("id") Long id);

    List<ShopProductCategory> getProductCateGoryByIndex();

}
