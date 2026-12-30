package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.shop.common.enums.ActivityType;
import com.ruoyi.shop.domain.ShopActivitySku;
import com.ruoyi.shop.domain.ShopOrderItem;
import com.ruoyi.shop.domain.ShopSeckillActivityTimeSku;
import com.ruoyi.shop.mapper.ShopOrderItemMapper;
import com.ruoyi.shop.model.ShopOrderItemRfidModel;
import com.ruoyi.shop.model.order.ShopOrderItemModel;
import com.ruoyi.shop.service.IShopActivitySkuService;
import com.ruoyi.shop.service.IShopOrderItemService;
import com.ruoyi.shop.service.IShopSeckillActivityTimeSkuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 订单中所包含的商品Service业务层处理
 *
 * @author ruoyi
 * @date 2021-02-22
 */
@Service
public class ShopOrderItemServiceImpl extends ServiceImpl<ShopOrderItemMapper, ShopOrderItem> implements IShopOrderItemService {

    @Autowired
    private IShopActivitySkuService shopActivitySkuService;

    @Autowired
    private IShopSeckillActivityTimeSkuService shopSeckillActivityTimeSkuService;

    @Override
    public List<ShopOrderItem> getOrderItemListByOrderId(Long orderId) {
        LambdaQueryWrapper<ShopOrderItem> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopOrderItem::getOrderId, orderId);
        return super.list(lqw);
    }

    @Override
    public Integer getBuyCount(Long orderId) {
        return baseMapper.getBuyCount(orderId);
    }

    @Override
    public boolean checkLimitProduct(Long activityProductId, Long skuId, Long memberId, Long num, Integer activityType) {
        Long limitCount;
        if (ActivityType.ACTIVITY.getCode().equals(activityType)) {
            ShopActivitySku shopActivitySku = shopActivitySkuService.getByAcProductId(activityProductId, null, skuId);
            limitCount = shopActivitySku.getLimitCount().longValue();
        } else {
            ShopSeckillActivityTimeSku shopSeckillActivityTimeSku = shopSeckillActivityTimeSkuService.getByAcProductId(activityProductId, null, skuId);
            limitCount = shopSeckillActivityTimeSku.getLimitCount().longValue();
        }
        if (limitCount.equals(0L)) {
            return true;
        }
        List<ShopOrderItem> shopOrderItemList = baseMapper.getLimitProductItem(activityProductId, skuId, memberId, activityType);
        return limitCount >= num + getItemCount(shopOrderItemList);
    }

    public Long getItemCount(List<ShopOrderItem> shopOrderItemList) {
        long count = 0L;
        for (ShopOrderItem shopOrderItem : shopOrderItemList) {
            count = count + shopOrderItem.getProductQuantity();
        }
        return count;
    }

    @Override
    public List<ShopOrderItem> getOrderItemByProductName(Long memberId, String productName) {
        return baseMapper.getShopOrderItemByProductName(memberId, productName);
    }

    @Override
    public List<ShopOrderItemRfidModel> getOrderItemRfidModelList(Long orderId) {
        return this.baseMapper.selectOrderItemRfidModelList(orderId);
    }

    @Override
    public void updateProductDeliveryQty(Long orderItemId, Integer productDeliveryQty) {
        LambdaUpdateWrapper<ShopOrderItem> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(ShopOrderItem::getProductDeliveryQty, productDeliveryQty)
                .eq(ShopOrderItem::getId, orderItemId);

        this.update(updateWrapper);
    }

    @Override
    public void updateProductReturnQty(Long orderItemId, Integer productReturnQty) {
        LambdaUpdateWrapper<ShopOrderItem> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(ShopOrderItem::getProductReturnQty, productReturnQty)
                .eq(ShopOrderItem::getId, orderItemId);

        this.update(updateWrapper);
    }

    @Override
    public List<ShopOrderItemModel> findAll(ShopOrderItemModel queryForm) {
        return baseMapper.findAll(queryForm);
    }

//    /**
//     * 获取销售价
//     */
//    @Override
//    public BigDecimal getSalePrice(Long orderId, Long productId, Long skuId) {
//        BigDecimal salePrice = BigDecimal.ZERO;
//        ShopOrderItem orderItem;
//        if (skuId == null) {
//            orderItem = super.getOne(new LambdaQueryWrapper<ShopOrderItem>()
//                    .eq(ShopOrderItem::getOrderId, orderId)
//                    .eq(ShopOrderItem::getProductId, productId));
//        } else {
//            orderItem = super.getOne(new LambdaQueryWrapper<ShopOrderItem>()
//                    .eq(ShopOrderItem::getOrderId, orderId)
//                    .eq(ShopOrderItem::getProductId, productId)
//                    .eq(ShopOrderItem::getProductSkuId, skuId));
//        }
//        if (orderItem != null) {
//            salePrice = orderItem.getProductPrice();
//        }
//        return salePrice;
//    }

}
