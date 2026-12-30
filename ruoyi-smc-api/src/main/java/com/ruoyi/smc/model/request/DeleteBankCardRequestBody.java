package com.ruoyi.smc.model.request;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class DeleteBankCardRequestBody extends RequestBody {

    @ApiModelProperty(value = "ID",example = "100", required = true)
    private Long Id;
}
