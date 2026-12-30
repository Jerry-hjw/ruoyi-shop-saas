package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopTakeDeliverySalespoint;
import com.ruoyi.shop.model.ShopTakeDeliverySalespointModel;

import java.util.List;

/**
 * 【请填写功能名称】Mapper接口
 *
 * @author ruoyi
 * @date 2022-06-27
 */
public interface ShopTakeDeliverySalespointMapper extends BaseMapper<ShopTakeDeliverySalespoint> {

    List<ShopTakeDeliverySalespointModel> getSalespointList();
}
