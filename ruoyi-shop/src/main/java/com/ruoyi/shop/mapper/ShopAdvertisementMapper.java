package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopAdvertisement;

import java.util.List;

/**
 * 商城广告Mapper接口
 *
 * @author ruoyi
 * @date 2021-02-25
 */
public interface ShopAdvertisementMapper extends BaseMapper<ShopAdvertisement> {

    List<ShopAdvertisement> getAdList();

}
