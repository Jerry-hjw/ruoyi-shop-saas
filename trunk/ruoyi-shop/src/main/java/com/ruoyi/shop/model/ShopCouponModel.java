package com.ruoyi.shop.model;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.ruoyi.shop.domain.ShopCoupon;
import com.ruoyi.shop.domain.ShopCouponBrandRelation;
import com.ruoyi.shop.domain.ShopCouponProductCategoryRelation;
import com.ruoyi.shop.domain.ShopCouponProductRelation;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 優惠券对象 shop_coupon
 *
 * @author ruoyi
 * @date 2020-12-22
 */
@Data
@ToString
@EqualsAndHashCode(callSuper=true)
@NoArgsConstructor
@Accessors(chain = true)
@KeySequence(value = "seq_shop_coupon")
public class ShopCouponModel extends ShopCoupon {

    private List<ShopCouponProductRelation> shopCouponProductRelationList;

    private List<ShopCouponProductCategoryRelation> shopCouponProductCategoryRelationList;

    private List<ShopCouponBrandRelation> shopCouponBrandRelationList;

}
