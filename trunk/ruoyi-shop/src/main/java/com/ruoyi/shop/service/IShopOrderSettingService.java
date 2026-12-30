package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopOrderSetting;
import com.ruoyi.shop.model.EmailSettingModel;
import com.ruoyi.shop.model.OrderSettingModel;

import java.util.List;

/**
 * 订单设置Service接口
 *
 * @author ruoyi
 * @date 2021-02-22
 */
public interface IShopOrderSettingService extends IService<ShopOrderSetting> {
    List<ShopOrderSetting> getAdList();

    boolean updateByPrimaryKeySelective(OrderSettingModel orderSettingModel);

    boolean updateEmailSetting(EmailSettingModel emailSettingModel);
}
