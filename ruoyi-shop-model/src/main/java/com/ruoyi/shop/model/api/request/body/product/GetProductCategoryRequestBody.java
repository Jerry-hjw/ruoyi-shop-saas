package com.ruoyi.shop.model.api.request.body.product;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;

public class GetProductCategoryRequestBody extends RequestBody {

    @ApiModelProperty(value = "分类ID", example = "0")
    private Long id;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
}
