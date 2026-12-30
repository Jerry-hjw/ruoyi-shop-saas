package com.ruoyi.pos.model.request;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ToTransferRequestBody extends RequestBody {

    @ApiModelProperty(value = "RFID编码列表")
    private String[] rfidList;

    @ApiModelProperty(value = "调拨单号", example = "127")
    private Long id;
}
