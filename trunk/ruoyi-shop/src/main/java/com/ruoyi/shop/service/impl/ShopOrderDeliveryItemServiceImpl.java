package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.shop.domain.ShopOrderDeliveryItem;
import com.ruoyi.shop.domain.ShopOrderDeliveryItemSendMailDomain;
import com.ruoyi.shop.mapper.ShopOrderDeliveryItemMapper;
import com.ruoyi.shop.service.IShopOrderDeliveryItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ShopOrderDeliveryItemServiceImpl extends ServiceImpl<ShopOrderDeliveryItemMapper, ShopOrderDeliveryItem> implements IShopOrderDeliveryItemService {


    @Override
    public List<ShopOrderDeliveryItemSendMailDomain> getOrderItemByOrderId(Long orderId) {
        return baseMapper.getOrderItemByOrderId(orderId);
    }
}
