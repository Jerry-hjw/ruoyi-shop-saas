package com.ruoyi.shop.model.api.response.body.takeDelivery;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.shop.model.order.PlaceOrderModel;

public class CheckTakeAreaResponseBody extends ResponseBody {
    private PlaceOrderModel placeOrderModel;

    public PlaceOrderModel getPlaceOrderModel() {
        return placeOrderModel;
    }

    public void setPlaceOrderModel(PlaceOrderModel placeOrderModel) {
        this.placeOrderModel = placeOrderModel;
    }
}
