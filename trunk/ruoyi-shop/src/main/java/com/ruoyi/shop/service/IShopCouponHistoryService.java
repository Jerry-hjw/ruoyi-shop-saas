package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.shop.domain.ShopCoupon;
import com.ruoyi.shop.domain.ShopCouponHistory;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.shop.model.coupon.PosCouponInfoModel;
import com.ruoyi.shop.model.coupon.ShopCouponHistoryModel;
import com.ruoyi.shop.model.order.PlaceOrderModel;

import java.util.List;

/**
 * 优惠券使用、领取历史Service接口
 *
 * @author ruoyi
 * @date 2021-02-26
 */
public interface IShopCouponHistoryService extends IService<ShopCouponHistory> {

    List<ShopCouponHistory> getCouponHistoryList(ShopCouponHistory couponHistory);

    Integer countMemberCoupon(Long memberId, Integer useStatus);

    TableDataInfo getCouponTableDataInfo(Long memberId, Integer h5CouponStatus, Integer pageSize, Integer currentPage);

    List<ShopCouponHistory> getAllShopCouponHistory();

    /**
     * 客户已领取的优惠券
     * @param memberId 客户ID
     * @return
     */
    List<ShopCouponHistoryModel> getUsedCouponHistory(Long memberId, Integer useStatus);

    List<ShopCouponHistoryModel> getCouponByStatusAndType(Long memberId, Integer useStatus, Integer type);

    boolean saveShopCouponHistory(Long memberId, ShopCoupon shopCoupon);

    void updateByPlaceOrder(ShopOrder shopOrder, PlaceOrderModel placeOrderModel);

    /**
     * 为会员发放优惠券
     */
    AjaxResult grantExclusiveCoupon(String couponId, int number, String phone);

    /**
     * 根据会员id、跟优惠券领取id查询 优惠券历史表信息
     * @param memberId
     * @param historyId
     * @return
     */
    PosCouponInfoModel getCouponInfoByMemberIdAndHistoryId(Long memberId, Long historyId);
}
