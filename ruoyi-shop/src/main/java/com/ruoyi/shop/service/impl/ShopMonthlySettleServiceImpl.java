package com.ruoyi.shop.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.shop.domain.ShopMonthlySettle;
import com.ruoyi.shop.form.ShopMonthlySettleForm;
import com.ruoyi.shop.mapper.ShopMonthlySettleMapper;
import com.ruoyi.shop.model.ShopMonthlySettlePayTypeModel;
import com.ruoyi.shop.service.IShopMonthlySettleService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 商城月结Service业务层处理
 *
 * @author haojun.wu
 * @date 2022-01-26
 */
@Service
public class ShopMonthlySettleServiceImpl extends ServiceImpl<ShopMonthlySettleMapper, ShopMonthlySettle> implements IShopMonthlySettleService {

    @Override
    public List<ShopMonthlySettle> getModelListByForm(ShopMonthlySettleForm queryForm) {
        LambdaQueryWrapper<ShopMonthlySettle> lqw = new LambdaQueryWrapper<>();
        lqw.orderByDesc(ShopMonthlySettle::getSettleTime);
        if (StringUtils.isNotBlank(queryForm.getSettleSn())) {
            lqw.like(ShopMonthlySettle::getSettleSn, queryForm.getSettleSn());
        }
        if (queryForm.getStatus() != null) {
            lqw.eq(ShopMonthlySettle::getStatus, queryForm.getStatus());
        }
        if (queryForm.getId() != null) {
            lqw.eq(ShopMonthlySettle::getId, queryForm.getId());
        }
        List<ShopMonthlySettle> list = super.list(lqw);
        if (list != null && list.size() > 0) {
            for (ShopMonthlySettle settle : list) {
                settle.setMonthlySettlePayTypeModelList(JSON.parseArray(settle.getAllPayType(), ShopMonthlySettlePayTypeModel.class));
            }
        }
        return list;
    }

}
