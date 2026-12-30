package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopProductLadder;
import com.ruoyi.shop.model.ShopProductLadderExample;

/**
 * 产品阶梯价格(只针对同商品)Mapper接口
 *
 * @author ruoyi
 * @date 2020-12-22
 */
public interface ShopProductLadderMapper extends BaseMapper<ShopProductLadder> {

    int deleteByExample(ShopProductLadderExample example);

}
