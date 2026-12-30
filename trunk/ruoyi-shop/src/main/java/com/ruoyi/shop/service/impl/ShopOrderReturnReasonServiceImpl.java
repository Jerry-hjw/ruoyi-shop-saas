package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.shop.domain.ShopOrderReturnReason;
import com.ruoyi.shop.mapper.ShopOrderReturnReasonMapper;
import com.ruoyi.shop.service.IShopOrderReturnReasonService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 退货原因Service业务层处理
 *
 * @author ruoyi
 * @date 2021-02-22
 */
@Service
public class ShopOrderReturnReasonServiceImpl extends ServiceImpl<ShopOrderReturnReasonMapper, ShopOrderReturnReason> implements IShopOrderReturnReasonService {

    @Override
    public boolean checkName(String name) {
        LambdaQueryWrapper<ShopOrderReturnReason> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopOrderReturnReason::getName, name);
        List<ShopOrderReturnReason> shopOrderReturnReasons = this.list(queryWrapper);
        return shopOrderReturnReasons.size() > 0;
    }
}
