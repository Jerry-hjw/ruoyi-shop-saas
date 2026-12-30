package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.shop.common.enums.IsPayAtTheStoreEnum;
import com.ruoyi.shop.domain.ShopTakeDeliveryPos;
import com.ruoyi.shop.mapper.ShopTakeDeliveryPosMapper;
import com.ruoyi.shop.service.IShopTakeDeliveryPosService;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 【请填写功能名称】Service业务层处理
 *
 * @author ruoyi
 * @date 2021-05-29
 */
@Service
public class ShopTakeDeliveryPosServiceImpl extends ServiceImpl<ShopTakeDeliveryPosMapper, ShopTakeDeliveryPos> implements IShopTakeDeliveryPosService {

    @Override
    public List<ShopTakeDeliveryPos> getListByDailySettlementTime(Date time, Integer isPayAtTheStore) {
        LambdaQueryWrapper<ShopTakeDeliveryPos> queryWrapper = new LambdaQueryWrapper<>();
        if (IsPayAtTheStoreEnum.Y.getCode().equals(isPayAtTheStore)) {
            queryWrapper.le(ShopTakeDeliveryPos::getDailySettlementCashTime, DateUtils.addDays(time, -1));
        } else {
            queryWrapper.le(ShopTakeDeliveryPos::getDailySettlementTime, DateUtils.addDays(time, -1));
        }
        return this.list(queryWrapper);
    }
}
