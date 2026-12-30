package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopHomeNewProduct;
import com.ruoyi.shop.domain.ShopProductRecommend;
import com.ruoyi.shop.model.ShopHomeNewProductExample;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 新鲜好物Mapper接口
 *
 * @author ruoyi
 * @date 2021-03-02
 */
public interface ShopProductRecommendMapper extends BaseMapper<ShopProductRecommend> {

    int updateByExampleSelective(@Param("record") ShopProductRecommend record, @Param("example") ShopHomeNewProductExample example);

    List<Long> getRecommendNewProduct();

    void deleteByProductId(@Param("productId") Long id);

    List<ShopHomeNewProduct> getNewProductByProductId(@Param("productId") Long id);

}
