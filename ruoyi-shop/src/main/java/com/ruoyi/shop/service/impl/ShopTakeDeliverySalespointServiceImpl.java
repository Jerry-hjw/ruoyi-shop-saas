package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.shop.domain.ShopTakeDeliverySalespoint;
import com.ruoyi.shop.mapper.ShopTakeDeliverySalespointMapper;
import com.ruoyi.shop.model.ShopTakeDeliverySalespointModel;
import com.ruoyi.shop.service.IShopTakeDeliverySalespointService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 【请填写功能名称】Service业务层处理
 *
 * @author ruoyi
 * @date 2022-06-27
 */
@Service
public class ShopTakeDeliverySalespointServiceImpl extends ServiceImpl<ShopTakeDeliverySalespointMapper, ShopTakeDeliverySalespoint> implements IShopTakeDeliverySalespointService {

    @Override
    public List<ShopTakeDeliverySalespointModel> findAll() {
        return baseMapper.getSalespointList();
    }
}
