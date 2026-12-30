package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopProductPricePercentage;
import com.ruoyi.shop.model.ShopProductPricePercentageModel;

/**
 * @author ligenlin
 * @create 2022-05:25-16:05
 */
public interface ShopProductPricePercentageService extends IService<ShopProductPricePercentage> {

    boolean add(ShopProductPricePercentageModel percentage);
}
