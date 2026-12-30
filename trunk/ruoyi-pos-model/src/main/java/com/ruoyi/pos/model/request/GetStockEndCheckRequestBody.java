package com.ruoyi.pos.model.request;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * GetStockEndCheckRequestBody
 *
 * @author haojun.wu
 */
@Data
public class GetStockEndCheckRequestBody extends RequestBody {

    @ApiModelProperty(value = "盘点单号")
    private Long checkId;

}
