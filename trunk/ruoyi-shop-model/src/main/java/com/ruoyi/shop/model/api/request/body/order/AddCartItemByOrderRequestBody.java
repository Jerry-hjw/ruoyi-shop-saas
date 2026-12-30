package com.ruoyi.shop.model.api.request.body.order;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * GetContentRequestBody
 *
 * @author ruoyi
 */
@Data
public class AddCartItemByOrderRequestBody extends RequestBody {

    @ApiModelProperty(value = "订单ID",example = "1")
    private Long orderId;

}
