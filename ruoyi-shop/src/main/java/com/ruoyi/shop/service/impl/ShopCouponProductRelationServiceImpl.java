package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.shop.domain.ShopCouponProductRelation;
import com.ruoyi.shop.mapper.ShopCouponProductRelationMapper;
import com.ruoyi.shop.service.IShopCouponProductRelationService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 优惠券和产品的关系Service业务层处理
 *
 * @author ruoyi
 * @date 2020-12-28
 */
@Service
public class ShopCouponProductRelationServiceImpl extends ServiceImpl<ShopCouponProductRelationMapper, ShopCouponProductRelation> implements IShopCouponProductRelationService {

    @Override
    public void deleteByCouponId(Long couponId) {
        LambdaQueryWrapper<ShopCouponProductRelation> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopCouponProductRelation::getCouponId, couponId);
        super.remove(lqw);
    }

    @Override
    public List<ShopCouponProductRelation> getListByCouponId(Long couponId) {
        LambdaQueryWrapper<ShopCouponProductRelation> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopCouponProductRelation::getCouponId, couponId);
        return super.list(lqw);
    }

    @Override
    public List<ShopCouponProductRelation> getListByProductId(Long productId) {
        LambdaQueryWrapper<ShopCouponProductRelation> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopCouponProductRelation::getProductId, productId);
        return super.list(lqw);
    }

    @Override
    public List<ShopCouponProductRelation> getByCouponIdAndProductId(Long couponId, Long productId) {
        LambdaQueryWrapper<ShopCouponProductRelation> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopCouponProductRelation::getProductId, productId);
        lqw.eq(ShopCouponProductRelation::getCouponId, couponId);
        return this.list(lqw);
    }

}
