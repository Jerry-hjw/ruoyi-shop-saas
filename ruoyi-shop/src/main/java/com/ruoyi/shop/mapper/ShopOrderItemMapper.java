package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopOrderItem;
import com.ruoyi.shop.model.ShopOrderItemRfidModel;
import com.ruoyi.shop.model.order.ShopOrderItemModel;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 订单中所包含的商品Mapper接口
 *
 * @author ruoyi
 * @date 2021-02-22
 */
public interface ShopOrderItemMapper extends BaseMapper<ShopOrderItem> {

    Integer getBuyCount(@Param("orderId") Long orderId);

    List<ShopOrderItem> getLimitProductItem(@Param("activityProductId") Long activityProductId, @Param("skuId") Long skuId, @Param("memberId") Long memberId, @Param("activityType") Integer activityType);

    List<ShopOrderItem> getShopOrderItemByProductName(@Param("memberId") Long memberId, @Param("productName") String productName);

    List<ShopOrderItemRfidModel> selectOrderItemRfidModelList(@Param("orderId") Long orderId);

    ShopOrderItem getShopOrderItemByQuery(@Param("productId")Long productId,@Param("orderSn") String orderSn);

    List<ShopOrderItemModel> findAll(ShopOrderItemModel queryForm);
}
