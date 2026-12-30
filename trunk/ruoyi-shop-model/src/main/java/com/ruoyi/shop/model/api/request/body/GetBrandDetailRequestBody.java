package com.ruoyi.shop.model.api.request.body;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 商品品牌详情model
 */
@ApiModel
@Data
public class GetBrandDetailRequestBody extends RequestBody {

    @ApiModelProperty(value = "品牌id", required = true)
    private Long id;

}
