package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopChangeProductPriceDetail;
import com.ruoyi.shop.model.ShopProductChangePriceDetailModel;

/**
 * 改价单详情Service接口
 *
 * @author ruoyi
 * @date 2022-02-17
 */
public interface IShopChangeProductPriceDetailService extends IService<ShopChangeProductPriceDetail> {

    ShopProductChangePriceDetailModel getDetailListById(Long changeProductPriceId);

}
