package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopArea;
import com.ruoyi.shop.model.ShopProvinceAreaModel;

import java.util.List;

/**
 * 商城地区Service接口
 *
 * @author ruoyi
 * @date 2021-03-19
 */
public interface IShopAreaService extends IService<ShopArea> {

    List<ShopProvinceAreaModel> getArea();

}
