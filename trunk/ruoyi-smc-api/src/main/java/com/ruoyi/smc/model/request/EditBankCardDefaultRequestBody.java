package com.ruoyi.smc.model.request;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class EditBankCardDefaultRequestBody extends RequestBody {

    @ApiModelProperty(value = "ID",example = "100", required = true)
    private Long Id;

    @ApiModelProperty(value = "是否默认", example = "0不是默认 1是默认", required = true)
    private Integer isDefault;
}
