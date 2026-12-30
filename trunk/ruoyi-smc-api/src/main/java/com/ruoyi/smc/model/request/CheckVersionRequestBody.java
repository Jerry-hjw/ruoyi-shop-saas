package com.ruoyi.smc.model.request;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class CheckVersionRequestBody extends RequestBody {
    @ApiModelProperty(value = "版本号")
    private String version;
}
