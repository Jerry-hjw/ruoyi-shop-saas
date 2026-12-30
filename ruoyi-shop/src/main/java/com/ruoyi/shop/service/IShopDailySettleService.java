package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopDailySettle;
import com.ruoyi.shop.form.ShopDailySettleForm;

import java.util.List;

/**
 * 商城日结Service接口
 *
 * @author haojun.wu
 * @date 2022-01-25
 */
public interface IShopDailySettleService extends IService<ShopDailySettle> {

    List<ShopDailySettle> getListByForm(ShopDailySettleForm queryForm);

}
