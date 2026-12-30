package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopProductAttribute;
import com.ruoyi.shop.model.ShopProductAttributeAndValueModel;
import com.ruoyi.shop.model.ShopProductAttributeExample;
import com.ruoyi.shop.model.ShopProductAttributeModel;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 商品属性参数Mapper接口
 *
 * @author ruoyi
 * @date 2020-12-21
 */
public interface ShopProductAttributeMapper extends BaseMapper<ShopProductAttribute> {

    List<ShopProductAttributeModel> getList(@Param("shopProductAttributeModel") ShopProductAttributeModel shopProductAttributeModel);

    List<ShopProductAttribute> selectByExample(ShopProductAttributeExample example);

    List<ShopProductAttributeAndValueModel> getShopProductAttributeAndValueList(@Param("productId") Long productId,@Param("warehouseType") Integer warehouseType);

    List<ShopProductAttribute> selectListByCategoryId(@Param("categoryId")Long categoryId);

    ShopProductAttribute getByNameAndType(@Param("pacId") Long pacId, @Param("name") String name, @Param("type") Integer type);
}
