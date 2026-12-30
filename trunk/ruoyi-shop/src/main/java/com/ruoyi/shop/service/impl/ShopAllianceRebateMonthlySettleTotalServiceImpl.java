package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.shop.domain.ShopAllianceRebateMonthlySettleTotal;
import com.ruoyi.shop.form.ShopAllianceRebateMonthlySettleTotalForm;
import com.ruoyi.shop.mapper.ShopAllianceRebateMonthlySettleTotalMapper;
import com.ruoyi.shop.model.ShopAllianceRebateMonthlySettleTotalModel;
import com.ruoyi.shop.service.IShopAllianceRebateMonthlySettleTotalService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Calendar;
import java.util.List;

/**
 * 加盟商月结（总）Service业务层处理
 *
 * @author ruoyi
 * @date 2022-01-10
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class ShopAllianceRebateMonthlySettleTotalServiceImpl extends ServiceImpl<ShopAllianceRebateMonthlySettleTotalMapper, ShopAllianceRebateMonthlySettleTotal> implements IShopAllianceRebateMonthlySettleTotalService {

    private final ShopAllianceRebateMonthlySettleTotalMapper allianceRebateMonthlySettleTotalMapper;

    @Override
    public List<ShopAllianceRebateMonthlySettleTotalModel> getModelListByForm(ShopAllianceRebateMonthlySettleTotalForm queryForm) {
        if (queryForm.getBeginTime() != null) { // 時間開始
            queryForm.setBeginTime(DateUtils.truncate(queryForm.getBeginTime(), Calendar.DATE));
        }
        if (queryForm.getEndTime() != null) { // 時間結束
            queryForm.setEndTime(DateUtils.ceiling(queryForm.getEndTime(), Calendar.DATE));
        }
        return this.allianceRebateMonthlySettleTotalMapper.selectModelListByForm(queryForm);
    }

}
