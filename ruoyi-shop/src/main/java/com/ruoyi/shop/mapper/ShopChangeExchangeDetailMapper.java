package com.ruoyi.shop.mapper;

import com.ruoyi.shop.domain.ShopChangeExchangeDetail;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * shop_change_exchange_detailMapper接口
 *
 * @author ruoyi
 * @date 2023-09-21
 */
public interface ShopChangeExchangeDetailMapper extends BaseMapper<ShopChangeExchangeDetail> {

    List<ShopChangeExchangeDetail> getListById(Long id);
}
