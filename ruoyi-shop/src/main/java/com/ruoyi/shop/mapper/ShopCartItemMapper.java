package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopCartItem;
import com.ruoyi.shop.model.ShopCartItemModel;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 购物车Mapper接口
 *
 * @author ruoyi
 * @date 2021-03-16
 */
public interface ShopCartItemMapper extends BaseMapper<ShopCartItem> {
    /**
     * 保税仓商品
     */
    List<ShopCartItemModel> getCartBondedListByMemberId(@Param("memberId") Long memberId);
    /**
     * 国内仓商品
     */
    List<ShopCartItemModel> getCartDomesticListByMemberId(@Param("memberId") Long memberId);
    /**
     * 海外仓商品
     */
    List<ShopCartItemModel> getCartOverseasListByMemberId(@Param("memberId") Long memberId);

    int updateQuantityById(@Param("id") Long id,@Param("quantity") Long quantity);

    String getActivityStatus(@Param("cartItemAcId") Long cartItemAcId,@Param("type") Integer type);

    List<ShopCartItem> getListByFranchiseeType(@Param("activityType") Integer activityType,
                                                     @Param("productId") Long productId,
                                                     @Param("skuId") Long skuId,
                                                     @Param("activityId") Long activityId,
                                                     @Param("warehouseType") Integer warehouseType,
                                                     @Param("franchiseeType") Integer franchiseeType);

}
