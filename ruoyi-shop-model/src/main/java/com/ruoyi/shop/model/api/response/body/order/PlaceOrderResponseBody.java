package com.ruoyi.shop.model.api.response.body.order;

import com.ruoyi.model.domain.ErpTakeArea;
import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.shop.model.order.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * AddCartItemResponseBody
 *
 * @author ruoyi
 */
@Data
public class PlaceOrderResponseBody extends ResponseBody {

    private PlaceOrderModel placeOrderModel;

    @ApiModelProperty(value = "国内仓订单金额超过设置的限额需要先进行实名认证才能下单")
    private String domesticAuthOrderAmount;

    @ApiModelProperty(value = "海外仓订单金额超过设置的限额需要先进行实名认证才能下单")
    private String overseasAuthOrderAmount;

    @ApiModelProperty(value = "提货地区")
    private List<ErpTakeArea> takeAreas;

}
