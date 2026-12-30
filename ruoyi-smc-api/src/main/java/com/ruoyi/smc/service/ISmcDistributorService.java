package com.ruoyi.smc.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopDistributor;
import com.ruoyi.smc.model.SmcCommissionModel;

public interface ISmcDistributorService extends IService<ShopDistributor> {

    ShopDistributor getByCode(String code);

}
