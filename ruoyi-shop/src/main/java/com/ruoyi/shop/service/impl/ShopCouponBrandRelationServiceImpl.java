package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.shop.domain.ShopCouponBrandRelation;
import com.ruoyi.shop.mapper.ShopCouponBrandRelationMapper;
import com.ruoyi.shop.service.IShopCouponBrandRelationService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 优惠券和品牌的关系Service业务层处理
 *
 * @author ruoyi
 * @date 2021-06-17
 */
@Service
public class ShopCouponBrandRelationServiceImpl extends ServiceImpl<ShopCouponBrandRelationMapper, ShopCouponBrandRelation> implements IShopCouponBrandRelationService {


    @Override
    public List<ShopCouponBrandRelation> getListByCouponId(Long couponId) {
        return baseMapper.selectListByCouponId(couponId);
    }

    @Override
    public void deleteByCouponId(Long couponId) {
        LambdaQueryWrapper<ShopCouponBrandRelation> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopCouponBrandRelation::getCouponId, couponId);
        this.remove(lqw);
    }

    @Override
    public List<ShopCouponBrandRelation> getByCouponIdAndBrandId(Long couponId, Long brandId) {
        LambdaQueryWrapper<ShopCouponBrandRelation> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopCouponBrandRelation::getBrandId, brandId);
        lqw.eq(ShopCouponBrandRelation::getCouponId, couponId);
        return this.list(lqw);
    }
}
