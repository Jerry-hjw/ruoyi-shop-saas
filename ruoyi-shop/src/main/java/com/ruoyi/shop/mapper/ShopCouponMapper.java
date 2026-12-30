package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopCoupon;
import com.ruoyi.shop.model.ShopCouponAndHistoryModel;
import com.ruoyi.shop.model.ShopCouponModel;
import org.apache.ibatis.annotations.Param;

import java.util.List;


/**
 * 優惠券Mapper接口
 *
 * @author ruoyi
 * @date 2020-12-22
 */
public interface ShopCouponMapper extends BaseMapper<ShopCoupon> {

    List<ShopCouponAndHistoryModel> getListByMember(@Param("memberId") Long memberId, @Param("useStatus") Integer useStatus, @Param("pageSize") Integer pageSize, @Param("currentPage") Integer currentPage);

    ShopCouponAndHistoryModel getShopCouponAndHistoryModel(@Param("id") Long id);

    List<ShopCouponModel> getCouponListCommon(@Param("gainType") Integer gainType, @Param("platform") Integer platform, @Param("useType") Integer useType);

    List<ShopCouponModel> getCouponListByCategory(@Param("gainType") Integer gainType,@Param("platform") Integer platform,@Param("useType") Integer useType,@Param("categoryId") Long categoryId);

    List<ShopCouponModel> getCouponListByProduct(@Param("gainType") Integer gainType,@Param("platform") Integer platform,@Param("useType") Integer useType,@Param("productId") Long productId);

    List<ShopCouponModel> getCouponListByBrand(@Param("gainType") Integer gainType,@Param("platform") Integer platform,@Param("useType") Integer useType,@Param("brandId") Long brandId);
}
