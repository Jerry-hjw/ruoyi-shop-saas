package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopDailySettleDetail;
import com.ruoyi.shop.form.ShopDailySettleDetailForm;

import java.util.List;

/**
 * 商城日结详情Service接口
 *
 * @author haojun.wu
 * @date 2022-01-25
 */
public interface IShopDailySettleDetailService extends IService<ShopDailySettleDetail> {

    List<ShopDailySettleDetail> getModelListByForm(ShopDailySettleDetailForm queryForm);

}
