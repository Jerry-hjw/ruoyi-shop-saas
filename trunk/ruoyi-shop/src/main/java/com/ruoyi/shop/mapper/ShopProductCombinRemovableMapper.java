package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopProduct;
import com.ruoyi.shop.domain.ShopProductCombinRemovable;
import com.ruoyi.shop.model.CombinProductModel;
import com.ruoyi.shop.model.ShopProductCombinRemovableModel;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 组合商品Mapper接口
 *
 * @author ruoyi
 * @date 2021-12-07
 */
public interface ShopProductCombinRemovableMapper extends BaseMapper<ShopProductCombinRemovable> {

    List<CombinProductModel> getCombinProductModels(@Param("mainId") Long mainId);

    List<ShopProductCombinRemovableModel> getModelListByProductCombinId(@Param("productCombinId") Long productCombinId);

    List<ShopProduct> getShopProductCombinRemovableList(Long productCombinId);
}
