package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopMemberPrice;
import com.ruoyi.shop.model.ShopMemberPriceExample;

/**
 * 商品会员价格Service接口
 *
 * @author ruoyi
 * @date 2020-12-22
 */
public interface IShopMemberPriceService extends IService<ShopMemberPrice> {
    int deleteByExample(ShopMemberPriceExample example);
}
