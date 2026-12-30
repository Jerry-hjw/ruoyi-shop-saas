package com.ruoyi.shop.model.api.request.body;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;

/**
 * GetContentRequestBody
 *
 * @author haojun.wu
 */
public class GetCouponCountRequestBody extends RequestBody {

    @ApiModelProperty(value = "H5优惠券状态", required = true)
    private Integer h5CouponStatus;

    public Integer getH5CouponStatus() {
        return h5CouponStatus;
    }

    public void setH5CouponStatus(Integer h5CouponStatus) {
        this.h5CouponStatus = h5CouponStatus;
    }
}
