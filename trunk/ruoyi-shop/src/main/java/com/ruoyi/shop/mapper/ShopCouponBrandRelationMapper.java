package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopCouponBrandRelation;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 优惠券和品牌的关系Mapper接口
 *
 * @author ruoyi
 * @date 2021-06-17
 */
public interface ShopCouponBrandRelationMapper extends BaseMapper<ShopCouponBrandRelation> {

    List<ShopCouponBrandRelation> selectListByCouponId(@Param("couponId") Long couponId);
}
