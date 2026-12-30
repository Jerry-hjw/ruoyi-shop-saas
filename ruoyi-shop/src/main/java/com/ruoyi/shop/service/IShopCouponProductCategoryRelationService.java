package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopCouponProductCategoryRelation;

import java.util.List;

/**
 * 优惠券和产品分类关系Service接口
 *
 * @author ruoyi
 * @date 2020-12-28
 */
public interface IShopCouponProductCategoryRelationService extends IService<ShopCouponProductCategoryRelation> {

    void deleteByCouponId(Long couponId);

    List<ShopCouponProductCategoryRelation> getListByCouponId(Long couponId);

    List<ShopCouponProductCategoryRelation> getByCouponIdAndProductId(Long couponId,Long productCategoryId);

}
