package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.shop.domain.ShopMonthlySettleDetail;
import com.ruoyi.shop.form.ShopMonthlySettleDetailForm;
import com.ruoyi.shop.mapper.ShopMonthlySettleDetailMapper;
import com.ruoyi.shop.service.IShopMonthlySettleDetailService;
import com.ruoyi.shop.utils.CommonUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 商城日结详情Service业务层处理
 *
 * @author haojun.wu
 * @date 2022-01-26
 */
@Service
public class ShopMonthlySettleDetailServiceImpl extends ServiceImpl<ShopMonthlySettleDetailMapper, ShopMonthlySettleDetail> implements IShopMonthlySettleDetailService {

    @Override
    public List<ShopMonthlySettleDetail> getModelListByForm(ShopMonthlySettleDetailForm queryForm) {
        LambdaQueryWrapper<ShopMonthlySettleDetail> lqw = new LambdaQueryWrapper<>();
        lqw.orderByDesc(ShopMonthlySettleDetail::getIsMonthly);
        lqw.orderByDesc(ShopMonthlySettleDetail::getOrderSn);
        lqw.orderByDesc(ShopMonthlySettleDetail::getOrderCreateTime);
        if (StringUtils.isNotBlank(queryForm.getOrderSn())) {
            lqw.like(ShopMonthlySettleDetail::getOrderSn, queryForm.getOrderSn());
        }
        if (queryForm.getMonthlySettleId() != null) {
            lqw.eq(ShopMonthlySettleDetail::getMonthlySettleId, queryForm.getMonthlySettleId());
        }
        List<ShopMonthlySettleDetail> list = list(lqw);
        if (list != null && list.size() > 0) {
            for (ShopMonthlySettleDetail d : list) {
                d.setMemberPhone(CommonUtils.mobileEncrypt(d.getMemberPhone()));
            }
        }
        return list;
    }

}
