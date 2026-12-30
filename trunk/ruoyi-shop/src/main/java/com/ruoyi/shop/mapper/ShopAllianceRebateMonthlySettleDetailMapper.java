package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopAllianceRebateMonthlySettleDetail;
import com.ruoyi.shop.model.ShopAllianceRebateMonthlySettleDetailModel;

import java.util.List;

/**
 * 加盟商月结清算详情Mapper接口
 *
 * @author ruoyi
 * @date 2022-01-04
 */
public interface ShopAllianceRebateMonthlySettleDetailMapper extends BaseMapper<ShopAllianceRebateMonthlySettleDetail> {

    List<ShopAllianceRebateMonthlySettleDetailModel> selectModelListByForm(ShopAllianceRebateMonthlySettleDetailModel queryForm);

}
