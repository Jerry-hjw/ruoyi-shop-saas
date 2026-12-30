package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.shop.domain.ShopMemberPrice;
import com.ruoyi.shop.mapper.ShopMemberPriceMapper;
import com.ruoyi.shop.model.ShopMemberPriceExample;
import com.ruoyi.shop.service.IShopMemberPriceService;
import org.springframework.stereotype.Service;

/**
 * 商品会员价格Service业务层处理
 *
 * @author ruoyi
 * @date 2020-12-22
 */
@Service
public class ShopMemberPriceServiceImpl extends ServiceImpl<ShopMemberPriceMapper, ShopMemberPrice> implements IShopMemberPriceService {

    @Override
    public int deleteByExample(ShopMemberPriceExample example) {
        return baseMapper.deleteByExample(example);
    }
}
