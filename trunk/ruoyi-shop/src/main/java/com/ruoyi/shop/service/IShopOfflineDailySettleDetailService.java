package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopOfflineDailySettleDetail;
import com.ruoyi.shop.form.ShopOfflineDailySettleDetailForm;
import com.ruoyi.shop.model.ShopOfflineDailySettleDetailModel;

import java.util.List;

/**
 * 线下销售及到店付款日结详情Service接口
 *
 * @author haojun.wu
 * @date 2022-01-20
 */
public interface IShopOfflineDailySettleDetailService extends IService<ShopOfflineDailySettleDetail> {

    List<ShopOfflineDailySettleDetailModel> getModelListByForm(ShopOfflineDailySettleDetailForm queryForm);

}
