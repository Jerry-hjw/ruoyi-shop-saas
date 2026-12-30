package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopHomeRecommendProduct;
import com.ruoyi.shop.model.GetRecommendModel;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 人气推荐商品Mapper接口
 *
 * @author ruoyi
 * @date 2021-03-03
 */
public interface ShopHomeRecommendProductMapper extends BaseMapper<ShopHomeRecommendProduct> {

    List<Long> getRecommendProduct();

    void deleteByProductId(@Param("productId") Long id);

    List<ShopHomeRecommendProduct> getRecommendProductByProductId(@Param("productId") Long id);

    List<GetRecommendModel> getRecommendList();

}
