package com.ruoyi.pos.model.request;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * GetStockAdjustDetailRequestBody
 *
 * @author haojun.wu
 */
@Data
public class GetStockAdjustDetailRequestBody extends RequestBody {

    @ApiModelProperty(value = "调节单号（可选）", example = "112")
    private Long adjustId;

}
