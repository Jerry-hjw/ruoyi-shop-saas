package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopMonthlySettle;
import com.ruoyi.shop.form.ShopMonthlySettleForm;

import java.util.List;

/**
 * 商城月结Service接口
 *
 * @author haojun.wu
 * @date 2022-01-26
 */
public interface IShopMonthlySettleService extends IService<ShopMonthlySettle> {

    List<ShopMonthlySettle> getModelListByForm(ShopMonthlySettleForm queryForm);

}
