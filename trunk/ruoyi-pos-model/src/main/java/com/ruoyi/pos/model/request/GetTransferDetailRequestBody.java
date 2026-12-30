package com.ruoyi.pos.model.request;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class GetTransferDetailRequestBody extends RequestBody {
    @ApiModelProperty(value = "调拨单号", example = "127")
    private Long id;
}
