package com.ruoyi.shop.model.api.request.body.activity;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * GetContentRequestBody
 *
 * @author ruoyi
 */
@Data
public class GetProductDetailRequestBody extends RequestBody {

    @ApiModelProperty(value = "商品id", required = true, example = "8")
    private Long id;

}
