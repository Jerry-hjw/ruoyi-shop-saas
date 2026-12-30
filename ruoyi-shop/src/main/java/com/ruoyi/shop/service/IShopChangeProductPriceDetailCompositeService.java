package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopChangeProductPriceDetailComposite;

import java.util.List;

/**
 * 改价单详情（复合商品）Service接口
 *
 * @author ruoyi
 * @date 2022-02-28
 */
public interface IShopChangeProductPriceDetailCompositeService extends IService<ShopChangeProductPriceDetailComposite> {

    List<ShopChangeProductPriceDetailComposite> getModelListById(Long changeProductPriceId, Long changeProductPriceDetailId);

}
