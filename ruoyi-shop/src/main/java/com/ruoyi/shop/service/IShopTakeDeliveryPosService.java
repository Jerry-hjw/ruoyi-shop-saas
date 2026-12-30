package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopTakeDeliveryPos;

import java.util.Date;
import java.util.List;

/**
 * 【请填写功能名称】Service接口
 *
 * @author ruoyi
 * @date 2021-05-29
 */
public interface IShopTakeDeliveryPosService extends IService<ShopTakeDeliveryPos> {

    List<ShopTakeDeliveryPos> getListByDailySettlementTime(Date time,Integer isPayAtTheStore);

}
