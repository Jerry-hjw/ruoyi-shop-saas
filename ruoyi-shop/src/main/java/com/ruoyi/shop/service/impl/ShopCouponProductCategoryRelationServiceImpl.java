package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.shop.domain.ShopCouponProductCategoryRelation;
import com.ruoyi.shop.mapper.ShopCouponProductCategoryRelationMapper;
import com.ruoyi.shop.service.IShopCouponProductCategoryRelationService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 优惠券和产品分类关系Service业务层处理
 *
 * @author ruoyi
 * @date 2020-12-28
 */
@Service
public class ShopCouponProductCategoryRelationServiceImpl extends ServiceImpl<ShopCouponProductCategoryRelationMapper, ShopCouponProductCategoryRelation> implements IShopCouponProductCategoryRelationService {

    @Override
    public void deleteByCouponId(Long couponId) {
        LambdaQueryWrapper<ShopCouponProductCategoryRelation> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopCouponProductCategoryRelation::getCouponId, couponId);
        super.remove(lqw);
    }

    @Override
    public List<ShopCouponProductCategoryRelation> getListByCouponId(Long couponId) {
        LambdaQueryWrapper<ShopCouponProductCategoryRelation> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopCouponProductCategoryRelation::getCouponId, couponId);
        return super.list(lqw);
    }

    @Override
    public List<ShopCouponProductCategoryRelation> getByCouponIdAndProductId(Long couponId, Long productCategoryId) {
        LambdaQueryWrapper<ShopCouponProductCategoryRelation> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopCouponProductCategoryRelation::getCouponId, couponId);
        lqw.eq(ShopCouponProductCategoryRelation::getProductCategoryId, productCategoryId);
        return super.list(lqw);
    }

}
