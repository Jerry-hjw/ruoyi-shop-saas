package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopAdjustCurrentAccount;
import com.ruoyi.shop.domain.ShopOrder;

import java.util.List;

/**
 * 流水调整Service接口
 *
 * @author ruoyi
 * @date 2022-04-14
 */
public interface IShopAdjustCurrentAccountService extends IService<ShopAdjustCurrentAccount> {
    Boolean handleCurrentAccount(ShopAdjustCurrentAccount shopAdjustCurrentAccount,ShopOrder shopOrder);
    List<ShopAdjustCurrentAccount> selectList(ShopAdjustCurrentAccount selectList);
}
