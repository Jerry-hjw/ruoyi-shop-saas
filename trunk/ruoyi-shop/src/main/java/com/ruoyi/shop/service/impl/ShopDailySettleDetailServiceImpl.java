package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.shop.domain.ShopDailySettleDetail;
import com.ruoyi.shop.form.ShopDailySettleDetailForm;
import com.ruoyi.shop.mapper.ShopDailySettleDetailMapper;
import com.ruoyi.shop.service.IShopDailySettleDetailService;
import com.ruoyi.shop.utils.CommonUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 商城日结详情Service业务层处理
 *
 * @author haojun.wu
 * @date 2022-01-25
 */
@Service
public class ShopDailySettleDetailServiceImpl extends ServiceImpl<ShopDailySettleDetailMapper, ShopDailySettleDetail> implements IShopDailySettleDetailService {

    @Override
    public List<ShopDailySettleDetail> getModelListByForm(ShopDailySettleDetailForm queryForm) {
        LambdaQueryWrapper<ShopDailySettleDetail> lqw = new LambdaQueryWrapper<>();
        lqw.orderByDesc(ShopDailySettleDetail::getIsMonthly);
        lqw.orderByDesc(ShopDailySettleDetail::getOrderSn);
        if (queryForm.getDailySettleId() != null) {
            lqw.eq(ShopDailySettleDetail::getDailySettleId, queryForm.getDailySettleId());
        }
        if (StringUtils.isNotEmpty(queryForm.getOrderSn())) {
            lqw.like(ShopDailySettleDetail::getOrderSn, queryForm.getOrderSn());
        }
        List<ShopDailySettleDetail> list = super.list(lqw);
        if (list != null && list.size() > 0) {
            for (ShopDailySettleDetail d : list) {
                d.setMemberPhone(CommonUtils.mobileEncrypt(d.getMemberPhone()));
            }
        }
        return list;
    }

}
