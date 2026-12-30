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
public class SelectCouponRequestBody extends RequestBody {

    @ApiModelProperty(value = "用户所持有优惠券ID")
    private Long id;

    @ApiModelProperty(value = "优惠券类型：运费优惠券,金额优惠券")
    private Integer type;

}
