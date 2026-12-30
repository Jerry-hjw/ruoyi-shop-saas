package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopChangeProductPriceDetailComposite;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 改价单详情（复合商品）Mapper接口
 *
 * @author ruoyi
 * @date 2022-02-28
 */
public interface ShopChangeProductPriceDetailCompositeMapper extends BaseMapper<ShopChangeProductPriceDetailComposite> {

    List<ShopChangeProductPriceDetailComposite> getModelListById(@Param("changeProductPriceId") Long changeProductPriceId, @Param("changeProductPriceDetailId") Long changeProductPriceDetailId);

}
