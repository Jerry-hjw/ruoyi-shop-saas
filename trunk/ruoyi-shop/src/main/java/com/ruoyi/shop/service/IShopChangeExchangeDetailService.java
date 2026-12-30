package com.ruoyi.shop.service;

import com.ruoyi.shop.domain.ShopChangeExchangeDetail;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * shop_change_exchange_detailService接口
 *
 * @author ruoyi
 * @date 2023-09-21
 */
public interface IShopChangeExchangeDetailService extends IService<ShopChangeExchangeDetail> {

    List<ShopChangeExchangeDetail> getListById(Long id);
}
