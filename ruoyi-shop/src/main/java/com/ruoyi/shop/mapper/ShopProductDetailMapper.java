package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopProductDetail;
import com.ruoyi.shop.form.H5ProductQueryForm;
import com.ruoyi.shop.model.ShopCateProductDetailModel;
import com.ruoyi.shop.model.ShopProductDetailModel;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * ShopProductDetailMapper
 *
 * @author ruoyi
 * @date 2020-12-14
 */
public interface ShopProductDetailMapper extends BaseMapper<ShopProductDetail> {

    List<ShopProductDetailModel> selectShopProductDetailModelList(H5ProductQueryForm queryForm);

    List<ShopProductDetailModel> getShopProductDetailModelList(ShopProductDetailModel queryForm);

    List<ShopCateProductDetailModel> getCateProductList(@Param("warehouseTypes") String warehouseTypes,
                                                        @Param("catePageSize") Integer catePageSize,
                                                        @Param("productPageSize") Integer productPageSize);

   Integer getProductPublishStatus(@Param("productId")Long productId,@Param("skuStockId") Long skuStockId, @Param("warehouseType")Integer warehouseType);
}
