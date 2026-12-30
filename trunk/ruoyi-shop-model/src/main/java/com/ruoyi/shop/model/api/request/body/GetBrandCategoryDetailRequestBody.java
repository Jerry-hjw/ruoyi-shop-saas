package com.ruoyi.shop.model.api.request.body;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel
@Data
public class GetBrandCategoryDetailRequestBody extends RequestBody {

    @ApiModelProperty(value = "一级分类的ID",example = "46")
    private Long id;

}
