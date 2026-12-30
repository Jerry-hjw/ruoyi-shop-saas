package com.ruoyi.shop.model.api.request.body.order;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * GetContentRequestBody
 *
 * @author ruoyi
 */
@Data
public class SubmitOrderRequestBody extends RequestBody {
    @ApiModelProperty(value = "订单ID")
    private Long orderId;

}
