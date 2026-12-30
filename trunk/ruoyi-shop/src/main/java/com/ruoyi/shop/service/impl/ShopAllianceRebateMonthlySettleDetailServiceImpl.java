package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.shop.domain.ShopAllianceRebateMonthlySettleDetail;
import com.ruoyi.shop.mapper.ShopAllianceRebateMonthlySettleDetailMapper;
import com.ruoyi.shop.model.ShopAllianceRebateMonthlySettleDetailModel;
import com.ruoyi.shop.service.IShopAllianceRebateMonthlySettleDetailService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 加盟商月结清算详情Service业务层处理
 *
 * @author ruoyi
 * @date 2022-01-04
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class ShopAllianceRebateMonthlySettleDetailServiceImpl extends ServiceImpl<ShopAllianceRebateMonthlySettleDetailMapper, ShopAllianceRebateMonthlySettleDetail> implements IShopAllianceRebateMonthlySettleDetailService {

    private final ShopAllianceRebateMonthlySettleDetailMapper allianceRebateMonthlySettleDetailMapper;

    @Override
    public List<ShopAllianceRebateMonthlySettleDetailModel> getModelListByForm(ShopAllianceRebateMonthlySettleDetailModel queryForm) {
        return this.allianceRebateMonthlySettleDetailMapper.selectModelListByForm(queryForm);
    }

}
