package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopOrderItem;
import com.ruoyi.shop.model.ShopOrderItemRfidModel;
import com.ruoyi.shop.model.order.ShopOrderItemModel;

import java.util.List;

/**
 * 订单中所包含的商品Service接口
 *
 * @author ruoyi
 * @date 2021-02-22
 */
public interface IShopOrderItemService extends IService<ShopOrderItem> {

    List<ShopOrderItem> getOrderItemListByOrderId(Long orderId);

    Integer getBuyCount(Long orderId);

    //判断活动商品是否超出限购数量
    boolean checkLimitProduct(Long activityProductId,Long skuId,Long memberId,Long num,Integer activityType);

    List<ShopOrderItem> getOrderItemByProductName(Long memberId,String productName);

    List<ShopOrderItemRfidModel> getOrderItemRfidModelList(Long orderId);

//    BigDecimal getSalePrice(Long orderId, Long productId, Long skuId);

    void updateProductDeliveryQty(Long orderItemId, Integer productDeliveryQty);

    void updateProductReturnQty(Long orderItemId, Integer productReturnQty);

    List<ShopOrderItemModel> findAll(ShopOrderItemModel queryForm);
}
