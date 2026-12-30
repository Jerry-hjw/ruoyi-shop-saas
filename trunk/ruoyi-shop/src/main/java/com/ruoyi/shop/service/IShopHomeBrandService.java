package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopHomeBrand;

import java.util.List;

/**
 * 首页推荐品牌Service接口
 *
 * @author ruoyi
 * @date 2020-12-30
 */
public interface IShopHomeBrandService extends IService<ShopHomeBrand> {
    List<Long> getHomeByBrandId();

    void deleteByBrandId(Long id);

    List<ShopHomeBrand> getHomeBrandBybrandId(Long id);


}
