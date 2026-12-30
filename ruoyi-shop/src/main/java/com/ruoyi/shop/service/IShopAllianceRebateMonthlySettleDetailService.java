package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopAllianceRebateMonthlySettleDetail;
import com.ruoyi.shop.model.ShopAllianceRebateMonthlySettleDetailModel;

import java.util.List;

/**
 * 加盟商月结清算详情Service接口
 *
 * @author ruoyi
 * @date 2022-01-04
 */
public interface IShopAllianceRebateMonthlySettleDetailService extends IService<ShopAllianceRebateMonthlySettleDetail> {

    List<ShopAllianceRebateMonthlySettleDetailModel> getModelListByForm(ShopAllianceRebateMonthlySettleDetailModel queryForm);

}
