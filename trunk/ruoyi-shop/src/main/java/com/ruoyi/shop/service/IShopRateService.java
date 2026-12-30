package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopRate;

/**
 * 商城税率模板Service接口
 *
 * @author ruoyi
 * @date 2021-04-14
 */
public interface IShopRateService extends IService<ShopRate> {

    ShopRate getByRateTemplateId(Long rateTemplateId);

}
