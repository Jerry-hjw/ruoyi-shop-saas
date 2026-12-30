package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopBrand;
import com.ruoyi.shop.domain.ShopProduct;
import com.ruoyi.shop.model.ShopProductCategoryBrandModel;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 商城產品品牌Mapper接口
 *
 * @author ruoyi
 * @date 2020-12-11
 */
public interface ShopBrandMapper extends BaseMapper<ShopBrand> {

    List<ShopBrand> getBrandList(@Param("firstLetter") String firstLetter, @Param("name") String name);

    List<ShopProduct> getBrandDetail(@Param("id") String id, @Param("pageSize") Integer pageSize, @Param("currentPage") Integer currentPage);

    List<ShopBrand> getBrandByProductCategoryId(@Param("productCategoryId") Long productCategoryId);

    List<ShopBrand> getShopBrandCount();

    ShopBrand getProductCount(@Param("brandId") Long brandId);

    List<ShopProductCategoryBrandModel> selectProductCategoryBrandModelList(@Param("brandIdList") List<Long> brandIdList);

    Long countBrandProductById(@Param("brandId") Long brandId);

}
