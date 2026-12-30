package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.shop.domain.ShopPayTypeStatus;
import com.ruoyi.shop.mapper.ShopPayTypeStatusMapper;
import com.ruoyi.shop.service.IShopPayTypeStatusService;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 支付类型表Service业务层处理
 *
 * @author ruoyi
 * @date 2021-06-03
 */
@Service
public class ShopPayTypeStatusServiceImpl extends ServiceImpl<ShopPayTypeStatusMapper, ShopPayTypeStatus> implements IShopPayTypeStatusService {

    @Override
    public Map<String, Object> getByWarehouse(Integer warehouseType) {
        Map<String, Object> map = new HashMap<>();
        LambdaQueryWrapper<ShopPayTypeStatus> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(ShopPayTypeStatus::getWarehouses, String.valueOf(warehouseType));
        queryWrapper.eq(ShopPayTypeStatus::getEnabled, true);
        List<ShopPayTypeStatus> shopPayTypeStatusList = this.list(queryWrapper);
        for (ShopPayTypeStatus shopPayTypeStatus : shopPayTypeStatusList) {
            map.put(shopPayTypeStatus.getType(), shopPayTypeStatus);
        }
        return map;
    }
}
