package com.ruoyi.pos.model.response;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.pos.model.InvalidRfidModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * GetHandleCheckUpdateResponseBody
 *
 * @author haojun.wu
 */
@Data
public class GetHandleCheckUpdateResponseBody extends ResponseBody {

    @ApiModelProperty(value = "匹配不成功的RFID列表")
    private List<InvalidRfidModel> invalidRfidModelList;

}
