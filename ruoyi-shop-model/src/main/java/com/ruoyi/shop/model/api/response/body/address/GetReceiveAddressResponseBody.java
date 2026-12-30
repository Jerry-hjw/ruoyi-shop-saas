package com.ruoyi.shop.model.api.response.body.address;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.shop.model.order.PlaceOrderModel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel
public class GetReceiveAddressResponseBody extends ResponseBody {

    private PlaceOrderModel placeOrderModel;
}
