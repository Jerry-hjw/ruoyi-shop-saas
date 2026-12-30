package com.ruoyi.shop.model.api.request.body.common;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * GetContentRequestBody
 *
 * @author ruoyi
 */
@Data
public class GetEnumRequestBody extends RequestBody {

    @ApiModelProperty(value = "枚举名称", required = true, example = "orderStatusEnum")
    private String enumName;

}
