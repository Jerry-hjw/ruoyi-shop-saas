package com.ruoyi.smc.model.response;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class CheckVersionResponseBody extends ResponseBody {
    @ApiModelProperty(value = "控制更新")
    private Integer updateType;

    @ApiModelProperty(value = "下载路径")
    private String path;

}
