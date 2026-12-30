package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopTakeDeliverySalespoint;
import com.ruoyi.shop.model.ShopTakeDeliverySalespointModel;

import java.util.List;

/**
 * 【请填写功能名称】Service接口
 *
 * @author ruoyi
 * @date 2022-06-27
 */
public interface IShopTakeDeliverySalespointService extends IService<ShopTakeDeliverySalespoint> {

    List<ShopTakeDeliverySalespointModel> findAll();
}
