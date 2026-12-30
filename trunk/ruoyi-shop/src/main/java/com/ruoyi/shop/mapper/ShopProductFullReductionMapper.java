package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopProductFullReduction;
import com.ruoyi.shop.model.ShopProductFullReductionExample;

/**
 * 产品满减(只针对同商品)Mapper接口
 *
 * @author ruoyi
 * @date 2020-12-22
 */
public interface ShopProductFullReductionMapper extends BaseMapper<ShopProductFullReduction> {

    int deleteByExample(ShopProductFullReductionExample example);

}
