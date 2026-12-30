package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopMonthlySettleDetail;
import com.ruoyi.shop.form.ShopMonthlySettleDetailForm;

import java.util.List;

/**
 * 商城日结详情Service接口
 *
 * @author haojun.wu
 * @date 2022-01-26
 */
public interface IShopMonthlySettleDetailService extends IService<ShopMonthlySettleDetail> {

    List<ShopMonthlySettleDetail> getModelListByForm(ShopMonthlySettleDetailForm queryForm);

}
