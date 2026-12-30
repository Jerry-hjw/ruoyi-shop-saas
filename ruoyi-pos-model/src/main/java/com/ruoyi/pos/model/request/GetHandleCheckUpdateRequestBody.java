package com.ruoyi.pos.model.request;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * GetHandleCheckUpdateRequestBody
 *
 * @author haojun.wu
 */
@Data
public class GetHandleCheckUpdateRequestBody extends RequestBody {

    @ApiModelProperty(value = "调节单号", example = "112")
    private Long checkId;

    @ApiModelProperty(value = "RFID List")
    private List<String> rfidList;

}
