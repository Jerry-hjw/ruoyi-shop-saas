package com.ruoyi.pos.model.response;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.pos.model.InvalidRfidModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class ToTransferResponseBody extends ResponseBody {

    @ApiModelProperty(value = "匹配不成功的RFID列表")
    private List<InvalidRfidModel> invalidRfidModelList;

    @ApiModelProperty(value = "调拨结果")
    private boolean result;

    @ApiModelProperty(value = "结果描述")
    private String message;

}
