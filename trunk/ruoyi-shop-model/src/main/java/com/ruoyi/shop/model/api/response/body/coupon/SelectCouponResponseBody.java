package com.ruoyi.shop.model.api.response.body.coupon;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.shop.model.order.PlaceOrderModel;
import lombok.Data;

import java.util.List;

@Data
public class SelectCouponResponseBody extends ResponseBody {

    private PlaceOrderModel placeOrderModel;

}
