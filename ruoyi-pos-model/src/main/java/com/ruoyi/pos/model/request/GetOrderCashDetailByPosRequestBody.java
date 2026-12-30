package com.ruoyi.pos.model.request;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * GetWarehouseRequestBody
 *
 * @author ruoyi
 */
@Data
public class GetOrderCashDetailByPosRequestBody extends RequestBody {

    @ApiModelProperty(value = "单号")
    private String orderSn;

}
