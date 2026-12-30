package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.shop.domain.ShopRate;
import com.ruoyi.shop.mapper.ShopRateMapper;
import com.ruoyi.shop.service.IShopRateService;
import org.springframework.stereotype.Service;

/**
 * 商城税率模板Service业务层处理
 *
 * @author ruoyi
 * @date 2021-04-14
 */
@Service
public class ShopRateServiceImpl extends ServiceImpl<ShopRateMapper, ShopRate> implements IShopRateService {

    @Override
    public ShopRate getByRateTemplateId(Long rateTemplateId) {
        LambdaQueryWrapper<ShopRate> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopRate::getRateTemplateId, rateTemplateId);
        return this.getOne(queryWrapper);
    }
}
