package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopAllianceRebateMonthlySettle;
import com.ruoyi.shop.form.ShopAllianceRebateMonthlySettleForm;
import com.ruoyi.shop.model.ShopAllianceRebateMonthlySettleModel;
import com.ruoyi.shop.model.ShopAllianceRebateMonthlySettleShowModel;

import java.util.Date;
import java.util.List;

/**
 * 加盟商月结Service接口
 *
 * @author ruoyi
 * @date 2022-01-04
 */
public interface IShopAllianceRebateMonthlySettleService extends IService<ShopAllianceRebateMonthlySettle> {

    List<ShopAllianceRebateMonthlySettleModel> getMonthlySettleModelList(Long parentId, Long franchiseeId,
                                                                         Integer franchiseeType, Long urbanDistrictId,
                                                                         Date beginTime, Date endTime);

    List<ShopAllianceRebateMonthlySettleShowModel> getModelListByQueryForm(ShopAllianceRebateMonthlySettleForm queryForm);

}
