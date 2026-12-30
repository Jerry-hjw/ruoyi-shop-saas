package com.ruoyi.smc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopProduct;
import com.ruoyi.smc.model.SmcHotProductModel;
import com.ruoyi.smc.model.SmcProductDetailModel;
import com.ruoyi.smc.model.SmcProductListModel;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface SmcProductMapper extends BaseMapper<ShopProduct> {

    SmcProductDetailModel getProductDetailBySeckill(@Param("shareRatio") BigDecimal shareRatio,
                                                    @Param("id") Long id);
    SmcProductDetailModel getProductDetailByActivity(@Param("franchiseeType") Integer franchiseeType,
                                                     @Param("shareRatio") BigDecimal shareRatio,
                                                     @Param("id") Long id);

    SmcProductDetailModel getProductDetail(@Param("franchiseeType") Integer franchiseeType,
                                           @Param("shareRatio") BigDecimal shareRatio,
                                           @Param("id") Long id,
                                           @Param("warehouseType") Integer warehouseType);

    List<SmcProductListModel> searchProduct(@Param("franchiseeType") Integer franchiseeType,
                                            @Param("shareRatio") BigDecimal shareRatio,
                                            @Param("warehouseType") Integer[] warehouseType,
                                            @Param("brandId") Long[] brandId,
                                            @Param("categoryId") Long[] categoryId,
                                            @Param("searchValue") String searchValue,
                                            @Param("minPrice") BigDecimal minPrice,
                                            @Param("maxPrice") BigDecimal maxPrice,
                                            @Param("isSortByComprehensive") Boolean isSortByComprehensive,
                                            @Param("isSortByPriceAsc") Boolean isSortByPriceAsc,
                                            @Param("isSortBySalesDesc") Boolean isSortBySalesDesc,
                                            @Param("isSortByCreateTimeDesc") Boolean isSortByCreateTimeDesc);
}
