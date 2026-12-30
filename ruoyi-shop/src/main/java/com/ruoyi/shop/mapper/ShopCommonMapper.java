package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.model.order.ShopOrderItemAndTakeModel;

import java.util.List;

/**
 * seckillActivityMapper接口
 *
 * @author ruoyi
 * @date 2020-12-14
 */
public interface ShopCommonMapper extends BaseMapper {

    List<ShopOrderItemAndTakeModel> getTakeItemModel();

}
