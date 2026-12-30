package com.ruoyi.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.InnerSaleProductModel;
import com.ruoyi.model.domain.ErpShopProduct;
import com.ruoyi.model.ShopCombinModel;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 商品信息Mapper接口
 *
 * @author ruoyi
 * @date 2020-12-21
 */
public interface ErpShopProductMapper extends BaseMapper<ErpShopProduct> {

    List<ShopCombinModel> setectCombinModelList(@Param("combineProductId") Long combineProductId);

    InnerSaleProductModel getInnerProduct(@Param("productId") Long productId);
}
