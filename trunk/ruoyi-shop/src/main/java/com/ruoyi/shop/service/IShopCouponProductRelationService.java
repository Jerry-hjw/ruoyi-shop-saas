package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopCouponProductRelation;

import java.util.List;

/**
 * 优惠券和产品的关系Service接口
 *
 * @author ruoyi
 * @date 2020-12-28
 */
public interface IShopCouponProductRelationService extends IService<ShopCouponProductRelation> {

    void deleteByCouponId(Long couponId);

    List<ShopCouponProductRelation> getListByCouponId(Long couponId);

    List<ShopCouponProductRelation> getListByProductId(Long productId);

    List<ShopCouponProductRelation> getByCouponIdAndProductId(Long couponId,Long productId);

}
