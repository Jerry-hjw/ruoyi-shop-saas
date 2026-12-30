package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopAllianceRebateMonthlySettleTotal;
import com.ruoyi.shop.form.ShopAllianceRebateMonthlySettleTotalForm;
import com.ruoyi.shop.model.ShopAllianceRebateMonthlySettleTotalModel;

import java.util.List;

/**
 * 加盟商月结（总）Mapper接口
 *
 * @author ruoyi
 * @date 2022-01-10
 */
public interface ShopAllianceRebateMonthlySettleTotalMapper extends BaseMapper<ShopAllianceRebateMonthlySettleTotal> {

    List<ShopAllianceRebateMonthlySettleTotalModel> selectModelListByForm(ShopAllianceRebateMonthlySettleTotalForm queryForm);

}
