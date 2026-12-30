package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopCouponBrandRelation;

import java.util.List;

/**
 * 优惠券和品牌的关系Service接口
 *
 * @author ruoyi
 * @date 2021-06-17
 */
public interface IShopCouponBrandRelationService extends IService<ShopCouponBrandRelation> {

    List<ShopCouponBrandRelation> getListByCouponId(Long couponId);

    void deleteByCouponId(Long couponId);

    List<ShopCouponBrandRelation> getByCouponIdAndBrandId(Long couponId, Long brandId);

}
