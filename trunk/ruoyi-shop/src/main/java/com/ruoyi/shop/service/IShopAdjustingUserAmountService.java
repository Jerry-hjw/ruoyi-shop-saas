package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopAdjustingUserAmount;

import java.util.List;

/**
 * 账户调整申请Service接口
 *
 * @author ruoyi
 * @date 2022-04-17
 */
public interface IShopAdjustingUserAmountService extends IService<ShopAdjustingUserAmount> {

    List<ShopAdjustingUserAmount> selectList(ShopAdjustingUserAmount queryForm);
    Boolean handle(ShopAdjustingUserAmount oldshopAdjustingUserAmount,ShopAdjustingUserAmount newShopAdjustingUserAmount);
}
