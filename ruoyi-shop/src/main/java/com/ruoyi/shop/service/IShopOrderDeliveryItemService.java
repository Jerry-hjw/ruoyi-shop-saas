package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopOrderDeliveryItem;
import com.ruoyi.shop.domain.ShopOrderDeliveryItemSendMailDomain;

import java.util.List;

public interface IShopOrderDeliveryItemService extends IService<ShopOrderDeliveryItem> {
    List<ShopOrderDeliveryItemSendMailDomain> getOrderItemByOrderId(Long orderId);
}
