package com.ruoyi.shop.service.impl;

import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.shop.mapper.ShopChangeExchangeDetailMapper;
import com.ruoyi.shop.domain.ShopChangeExchangeDetail;
import com.ruoyi.shop.service.IShopChangeExchangeDetailService;

import java.util.List;

/**
 * shop_change_exchange_detailService业务层处理
 *
 * @author ruoyi
 * @date 2023-09-21
 */
@Service
public class ShopChangeExchangeDetailServiceImpl extends ServiceImpl<ShopChangeExchangeDetailMapper, ShopChangeExchangeDetail> implements IShopChangeExchangeDetailService {

    @Override
    public List<ShopChangeExchangeDetail> getListById(Long id) {
        return baseMapper.getListById(id);
    }
}
