package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopPayTypeStatus;

import java.util.Map;

/**
 * 支付类型表Service接口
 *
 * @author ruoyi
 * @date 2021-06-03
 */
public interface IShopPayTypeStatusService extends IService<ShopPayTypeStatus> {

    Map<String,Object> getByWarehouse(Integer warehouseType);

}
