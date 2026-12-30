package com.ruoyi.shop.model.api.request.body.common;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * GetSysConfigRequestBody
 *
 * @author ruoyi
 */
@Data
public class GetSysConfigRequestBody extends RequestBody {

    @ApiModelProperty(value = "key", required = true, example = "file.max.size")
    private String key;

}
