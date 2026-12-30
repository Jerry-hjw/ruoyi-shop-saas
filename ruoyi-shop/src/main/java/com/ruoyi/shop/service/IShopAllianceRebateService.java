package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopAllianceRebate;

import java.util.List;

/**
 * 加盟商返利Service接口
 *
 * @author ruoyi
 * @date 2021-12-28
 */
public interface IShopAllianceRebateService extends IService<ShopAllianceRebate> {
    List<ShopAllianceRebate> getList();
}
