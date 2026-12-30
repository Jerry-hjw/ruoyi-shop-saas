package com.ruoyi.pos.model.response;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class PrintRfidCallbackResponseBody extends ResponseBody {

    @ApiModelProperty(value = "调拨结果")
    private boolean result;

    @ApiModelProperty(value = "结果描述")
    private String message;

}
