package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopOfflineDailySettle;
import com.ruoyi.shop.form.ShopOfflineDailySettleForm;
import com.ruoyi.shop.model.ShopOfflineDailySettleModel;

import java.util.List;

/**
 * 线下销售及到店付款日结Service接口
 *
 * @author hojun.wu
 * @date 2022-01-20
 */
public interface IShopOfflineDailySettleService extends IService<ShopOfflineDailySettle> {

    List<ShopOfflineDailySettleModel> getModelListByForm(ShopOfflineDailySettleForm queryForm);

}
