package com.ruoyi.shop.model.api.request.body.coupon;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * GetContentRequestBody
 *
 * @author ruoyi
 */
@Data
public class GetCouponByProductIdRequestBody extends RequestBody {

    @ApiModelProperty(value = "商品ID", required = true, example = "1")
    private Long productId;

}
