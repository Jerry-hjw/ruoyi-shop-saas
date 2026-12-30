package com.ruoyi.shop.model.api.request.body;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;

/**
 * GetContentRequestBody
 *
 * @author haojun.wu
 */
public class GetCouponDetailRequestBody extends RequestBody {

    @ApiModelProperty(value = "优惠券历史ID", required = true, example = "8")
    private Long id;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
}
