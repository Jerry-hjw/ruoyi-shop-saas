package com.ruoyi.shop.model.api.request.body.order;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;

/**
 * GetContentRequestBody
 *
 * @author ruoyi
 */
public class UpdateCartRequestBody extends RequestBody {

    @ApiModelProperty(value = "购物车ID",example = "2")
    private Long id;

    @ApiModelProperty(value = "购买数量",example = "2")
    private Long quantity;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getQuantity() {
        return quantity;
    }

    public void setQuantity(Long quantity) {
        this.quantity = quantity;
    }
}
