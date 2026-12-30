package com.ruoyi.pos.model.request;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * GetStockCheckRecordRequestBody
 *
 * @author haojun.wu
 */
@Data
public class GetStockCheckRecordRequestBody extends RequestBody {

    @ApiModelProperty(value = "仓库ID", example = "65")
    private Long warehouseId;

    @ApiModelProperty(value = "子仓库ID", example = "65")
    private Long warehouseSubId;

}
