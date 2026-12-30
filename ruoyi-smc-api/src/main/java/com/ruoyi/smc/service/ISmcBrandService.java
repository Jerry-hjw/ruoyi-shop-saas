package com.ruoyi.smc.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopBrand;
import com.ruoyi.smc.model.SmcBrandListModel;

import java.util.List;

public interface ISmcBrandService extends IService<ShopBrand> {

    List<SmcBrandListModel> getBrands();

}
