package com.ruoyi.smc.model.request;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * GetOrderDetailRequestBody
 */
@Data
public class GetOrderDetailRequestBody extends RequestBody {

    @ApiModelProperty(value = "订单编号", required = true, example = "000001")
    private String orderSn;

}
