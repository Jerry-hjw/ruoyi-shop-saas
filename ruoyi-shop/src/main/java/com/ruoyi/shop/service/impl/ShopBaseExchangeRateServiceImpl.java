package com.ruoyi.shop.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.shop.domain.ShopBaseExchangeRate;
import com.ruoyi.shop.mapper.ShopBaseExchangeRateMapper;
import com.ruoyi.shop.service.IShopBaseExchangeRateService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Date;
import java.util.Objects;

/**
 * 基础汇率Service业务层处理
 *
 * @author ruoyi
 * @date 2023-09-06
 */
@Service
public class ShopBaseExchangeRateServiceImpl extends ServiceImpl<ShopBaseExchangeRateMapper, ShopBaseExchangeRate> implements IShopBaseExchangeRateService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveOrUpdateBatch(Collection<ShopBaseExchangeRate> entityList) {
        if (!CollectionUtil.isEmpty(entityList)) {
            for (ShopBaseExchangeRate shopBaseExchangeRate : entityList) {
                ShopBaseExchangeRate obj = this.lambdaQuery()
                        .eq(ShopBaseExchangeRate::getSourceCurrency, shopBaseExchangeRate.getSourceCurrency())
                        .eq(ShopBaseExchangeRate::getTargetCurrency, shopBaseExchangeRate.getTargetCurrency())
                        .one();

                if (!Objects.isNull(obj)) {
                    obj.setExchangeRate(shopBaseExchangeRate.getExchangeRate());
                    obj.setUpdateTime(new Date());
                     updateById(obj);
                }else {
                    shopBaseExchangeRate.setCreateTime(new Date());
                    save(shopBaseExchangeRate);
                }
            }
            return true;
        }

        return false;
    }

    @Override
    public ShopBaseExchangeRate getOne(String sourceCurrency, String targetCurrency) {
        LambdaQueryWrapper<ShopBaseExchangeRate> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopBaseExchangeRate::getSourceCurrency, sourceCurrency);
        lqw.eq(ShopBaseExchangeRate::getTargetCurrency, targetCurrency);
        return this.getOne(lqw);
    }
}
