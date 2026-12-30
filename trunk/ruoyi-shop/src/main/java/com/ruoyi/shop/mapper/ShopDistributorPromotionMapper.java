package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopDistributorPromotion;
import com.ruoyi.shop.model.DistributorPromotionModel;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 【分销商促销】Mapper接口
 *
 * @author ruoyi
 * @date 2021-11-17
 */
public interface ShopDistributorPromotionMapper extends BaseMapper<ShopDistributorPromotion> {

    List<DistributorPromotionModel> getList(DistributorPromotionModel distributorPromotionModel);

    DistributorPromotionModel getDetail(@Param("id") Long id);

    DistributorPromotionModel getDetailByProductId(@Param("productId") Long productId);
}
