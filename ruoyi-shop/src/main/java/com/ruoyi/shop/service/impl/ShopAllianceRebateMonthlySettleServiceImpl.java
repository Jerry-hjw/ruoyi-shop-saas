package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.shop.domain.ShopAllianceRebateMonthlySettle;
import com.ruoyi.shop.form.ShopAllianceRebateMonthlySettleForm;
import com.ruoyi.shop.mapper.ShopAllianceRebateMonthlySettleMapper;
import com.ruoyi.shop.model.ShopAllianceRebateMonthlySettleModel;
import com.ruoyi.shop.model.ShopAllianceRebateMonthlySettleShowModel;
import com.ruoyi.shop.service.IShopAllianceRebateMonthlySettleService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * 加盟商月结Service业务层处理
 *
 * @author ruoyi
 * @date 2022-01-04
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class ShopAllianceRebateMonthlySettleServiceImpl extends ServiceImpl<ShopAllianceRebateMonthlySettleMapper, ShopAllianceRebateMonthlySettle> implements IShopAllianceRebateMonthlySettleService {

    private final ShopAllianceRebateMonthlySettleMapper allianceRebateMonthlySettleMapper;

    @Override
    public List<ShopAllianceRebateMonthlySettleModel> getMonthlySettleModelList(Long parentId, Long franchiseeId,
                                                                                Integer franchiseeType, Long urbanDistrictId,
                                                                                Date beginTime, Date endTime) {
        return this.allianceRebateMonthlySettleMapper.selectMonthlySettleModelList(parentId, franchiseeId, franchiseeType, urbanDistrictId, beginTime, endTime);
    }

    @Override
    public List<ShopAllianceRebateMonthlySettleShowModel> getModelListByQueryForm(ShopAllianceRebateMonthlySettleForm queryForm) {
        if (queryForm.getBeginTime() != null) {
            queryForm.setBeginTime(DateUtils.truncate(queryForm.getBeginTime(), Calendar.DATE));
        }
        if (queryForm.getEndTime() != null) {
            queryForm.setEndTime(DateUtils.ceiling(queryForm.getEndTime(), Calendar.DATE));
        }
        return this.allianceRebateMonthlySettleMapper.selectModelListByQueryForm(queryForm);
    }

}
