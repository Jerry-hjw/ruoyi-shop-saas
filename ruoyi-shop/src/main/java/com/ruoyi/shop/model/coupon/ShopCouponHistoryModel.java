package com.ruoyi.shop.model.coupon;

import com.ruoyi.shop.domain.ShopCartItem;
import com.ruoyi.shop.domain.ShopCouponHistory;
import com.ruoyi.shop.model.ShopCouponModel;
import lombok.Data;

import java.util.List;

@Data
public class ShopCouponHistoryModel extends ShopCouponHistory {

    private ShopCouponModel shopCouponModel;

    private boolean flag = false;

    List<ShopCartItem> shopCartItemList;

}
