package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopOrderDeliveryItem;
import com.ruoyi.shop.domain.ShopOrderDeliveryItemSendMailDomain;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ShopOrderDeliveryItemMapper extends BaseMapper<ShopOrderDeliveryItem> {

    List<ShopOrderDeliveryItemSendMailDomain> getOrderItemByOrderId(@Param("orderId") Long orderId);

    ShopOrderDeliveryItemSendMailDomain getOutStockQty(@Param("orderId") Long orderId, @Param("productId") Long productId, @Param("productSkuId") Long productSkuId);
}
