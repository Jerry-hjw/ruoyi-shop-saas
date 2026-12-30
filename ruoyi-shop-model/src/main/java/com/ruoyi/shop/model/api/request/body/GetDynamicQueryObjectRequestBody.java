package com.ruoyi.shop.model.api.request.body;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import com.ruoyi.shop.model.common.DynamicSearchModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * GetContentRequestBody
 *
 * @author haojun.wu
 */
@Data
public class GetDynamicQueryObjectRequestBody extends RequestBody {

    @ApiModelProperty(value = "类别ID")
    private Long categoryId;

    @ApiModelProperty(value = "关键词")
    private String keywords;

}
