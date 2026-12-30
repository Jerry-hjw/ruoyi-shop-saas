package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopMemberPrice;
import com.ruoyi.shop.model.ShopMemberPriceExample;

/**
 * 商品会员价格Mapper接口
 *
 * @author ruoyi
 * @date 2020-12-22
 */
public interface ShopMemberPriceMapper extends BaseMapper<ShopMemberPrice> {

    int deleteByExample(ShopMemberPriceExample example);

}
