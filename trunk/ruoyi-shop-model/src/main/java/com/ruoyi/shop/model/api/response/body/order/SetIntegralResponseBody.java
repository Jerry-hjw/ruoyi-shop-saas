package com.ruoyi.shop.model.api.response.body.order;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.shop.model.order.PlaceOrderModel;
import lombok.Data;

/**
 * AddCartItemResponseBody
 *
 * @author ruoyi
 */
@Data
public class SetIntegralResponseBody extends ResponseBody {

    private PlaceOrderModel placeOrderModel;



}
