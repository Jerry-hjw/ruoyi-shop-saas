package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopTransportRule;

import java.math.BigDecimal;
import java.util.List;

/**
 * 商城运费规则Service接口
 *
 * @author ruoyi
 * @date 2021-03-19
 */
public interface IShopTransportRuleService extends IService<ShopTransportRule> {

    List<ShopTransportRule> getByTemId(Long templateId, String name, BigDecimal price);

    BigDecimal getPrice(Long templateId, String name, BigDecimal price,Long addressId);

}
