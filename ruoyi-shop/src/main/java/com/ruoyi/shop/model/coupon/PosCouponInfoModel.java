package com.ruoyi.shop.model.coupon;

import com.ruoyi.shop.domain.ShopCoupon;
import lombok.Data;

@Data
public class PosCouponInfoModel extends ShopCoupon {

    /**
     * 优惠券领取ID
     */
    private Long historyId;

    /**
     * 会员ID
     */
    private Long memberId;

    /**
     * 使用状态：0->未使用；1->已使用；2->已过期
     */
    private Integer useStatus;

}
