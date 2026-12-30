package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopCouponHistory;
import com.ruoyi.shop.form.ShopCouponForm;
import com.ruoyi.shop.model.H5ShopCouponModel;
import com.ruoyi.shop.model.coupon.PosCouponInfoModel;
import com.ruoyi.shop.model.coupon.ShopCouponHistoryModel;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 优惠券使用、领取历史Mapper接口
 *
 * @author ruoyi
 * @date 2021-02-26
 */
public interface ShopCouponHistoryMapper extends BaseMapper<ShopCouponHistory> {

    List<H5ShopCouponModel> selectH5ShopCouponModelList(@Param("form") ShopCouponForm shopCouponForm);

    List<ShopCouponHistory> getAllShopCouponHistory();

    List<ShopCouponHistoryModel> getUsedCouponHistory(@Param("memberId") Long memberId, @Param("useStatus") Integer useStatus);

    List<ShopCouponHistoryModel> getCouponByStatusAndType(@Param("memberId") Long memberId, @Param("useStatus") Integer useStatus,  @Param("type") Integer type);

    Integer countCouponHistoryByStatus(@Param("couponStatus") Integer couponStatus, @Param("memberId") Long memberId,@Param("platform") Integer[] platform,@Param("useStatus") Integer useStatus);

    PosCouponInfoModel getCouponInfoByMemberIdAndHistoryId(@Param("memberId") Long memberId, @Param("historyId") Long historyId);

    Integer countCouponHistoryByCurrentTime(@Param("couponStatus")Integer couponStatus,  @Param("memberId") Long memberId,@Param("platform") Integer[] platform, @Param("useStatus") Integer h5CouponStatus);

    List<H5ShopCouponModel> selectH5ShopCouponModelListByTime(@Param("form")ShopCouponForm shopCouponForm);
}
