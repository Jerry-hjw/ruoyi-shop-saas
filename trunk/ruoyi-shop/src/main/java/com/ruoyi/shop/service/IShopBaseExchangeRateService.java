package com.ruoyi.shop.service;

import com.ruoyi.shop.domain.ShopBaseExchangeRate;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.Collection;

/**
 * 基础汇率Service接口
 *
 * @author ruoyi
 * @date 2023-09-06
 */
public interface IShopBaseExchangeRateService extends IService<ShopBaseExchangeRate> {

    boolean saveOrUpdateBatch(Collection<ShopBaseExchangeRate> entityList);

    ShopBaseExchangeRate getOne(String sourceCurrency, String targetCurrency);
}
