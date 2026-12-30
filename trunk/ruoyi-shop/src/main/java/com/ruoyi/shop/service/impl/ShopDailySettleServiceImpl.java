package com.ruoyi.shop.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.shop.domain.ShopDailySettle;
import com.ruoyi.shop.form.ShopDailySettleForm;
import com.ruoyi.shop.mapper.ShopDailySettleMapper;
import com.ruoyi.shop.model.ShopDailySettlePayTypeModel;
import com.ruoyi.shop.service.IShopDailySettleService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 商城日结Service业务层处理
 *
 * @author haojun.wu
 * @date 2022-01-25
 */
@Service
public class ShopDailySettleServiceImpl extends ServiceImpl<ShopDailySettleMapper, ShopDailySettle> implements IShopDailySettleService {

    @Override
    public List<ShopDailySettle> getListByForm(ShopDailySettleForm queryForm) {
        LambdaQueryWrapper<ShopDailySettle> lqw = new LambdaQueryWrapper<>();
        lqw.orderByDesc(ShopDailySettle::getSettleTime);
        if (StringUtils.isNotBlank(queryForm.getSettleSn())) {
            lqw.like(ShopDailySettle::getSettleSn, queryForm.getSettleSn());
        }
        if (queryForm.getStatus() != null) {
            lqw.eq(ShopDailySettle::getStatus, queryForm.getStatus());
        }
        if (queryForm.getId() != null) {
            lqw.eq(ShopDailySettle::getId, queryForm.getId());
        }
        List<ShopDailySettle> list = super.list(lqw);
        if (list != null && list.size() > 0) {
            for (ShopDailySettle settle : list) {
                settle.setDailySettlePayTypeModelList(JSON.parseArray(settle.getAllPayType(), ShopDailySettlePayTypeModel.class));
            }
        }
        return list;
    }

}
