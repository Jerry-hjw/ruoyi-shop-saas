package com.ruoyi.pos.model.request;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import com.ruoyi.pos.model.PosAdjustRfidModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * GetHandleStockAdjustRequestBody
 *
 * @author haojun.wu
 */
@Data
public class GetHandleStockAdjustRequestBody extends RequestBody {

    @ApiModelProperty(value = "调节单号", example = "112")
    private Long adjustId;

    @ApiModelProperty(value = "RFID List")
    private List<PosAdjustRfidModel> adjustRfidModelList;

}
