package com.ruoyi.smc.model.request;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class NoticeDetailRequestBody extends RequestBody {
    @ApiModelProperty(value = "通知id", required = true, example = "8")
    private Long id;

}
