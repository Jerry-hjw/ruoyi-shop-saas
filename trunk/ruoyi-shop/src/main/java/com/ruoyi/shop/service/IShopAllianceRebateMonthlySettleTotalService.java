package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopAllianceRebateMonthlySettleTotal;
import com.ruoyi.shop.form.ShopAllianceRebateMonthlySettleTotalForm;
import com.ruoyi.shop.model.ShopAllianceRebateMonthlySettleTotalModel;

import java.util.List;

/**
 * 加盟商月结（总）Service接口
 *
 * @author ruoyi
 * @date 2022-01-10
 */
public interface IShopAllianceRebateMonthlySettleTotalService extends IService<ShopAllianceRebateMonthlySettleTotal> {

    List<ShopAllianceRebateMonthlySettleTotalModel> getModelListByForm(ShopAllianceRebateMonthlySettleTotalForm queryForm);

}
