package com.ruoyi.smc.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopAdvertisement;
import com.ruoyi.smc.model.SmcAdvertisementModel;

import java.util.List;

public interface ISmcAdvertisementService extends IService<ShopAdvertisement> {

    List<SmcAdvertisementModel> getList();

}
