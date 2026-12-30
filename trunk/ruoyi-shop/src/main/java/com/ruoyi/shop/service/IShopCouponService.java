package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopCoupon;
import com.ruoyi.shop.model.ShopCouponAndHistoryModel;
import com.ruoyi.shop.model.ShopCouponModel;

import java.util.List;


/**
 * 優惠券Service接口
 *
 * @author ruoyi
 * @date 2020-12-22
 */
public interface IShopCouponService extends IService<ShopCoupon> {

    boolean saveCoupon(ShopCoupon shopCoupon);

    boolean updateCoupon(ShopCoupon shopCoupon);

    List<ShopCouponAndHistoryModel> getListByMember(Long memberId, Integer status, String pageSize, String currentPage);

    ShopCouponAndHistoryModel getShopCouponAndHistoryModel(Long id);

    /**
     * 通过useType获取的优惠券列表
     * @return
     */
    List<ShopCouponModel> getCouponListByUseType(Integer gainType, Integer platform, Integer useType, Long objId);

    boolean updateByCount(ShopCoupon shopCoupon,Long num,Integer type);

    boolean deleteById(Long id);

}
