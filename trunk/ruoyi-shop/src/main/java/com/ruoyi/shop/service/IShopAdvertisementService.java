package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopAdvertisement;

import java.util.List;
import java.util.Map;

/**
 * 商城广告Service接口
 *
 * @author ruoyi
 * @date 2021-02-25
 */
public interface IShopAdvertisementService extends IService<ShopAdvertisement> {


    List<Map<String,Object>> getShopAdvertisement();

    List<ShopAdvertisement> getAdList();

    boolean updateStatus(Long id,String status);

}
