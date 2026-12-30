package com.ruoyi.shop.model.api.request.body.product;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;

public class GetProductCategoryListRequestBody extends RequestBody {

    @ApiModelProperty(value = "父级分类ID（0为一级分类）", example = "0")
    private Long parentId;

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

}
