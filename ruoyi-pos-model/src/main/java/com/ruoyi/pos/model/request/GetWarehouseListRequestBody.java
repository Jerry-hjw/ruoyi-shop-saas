package com.ruoyi.pos.model.request;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * GetWarehouseRequestBody
 *
 * @author haojun.wu
 */
@Data
public class GetWarehouseListRequestBody extends RequestBody {

    @ApiModelProperty(value = "仓库类型（可选）", example = "字符类型，可以传多个类型，用英文逗号隔开：0->保税仓；1->国内仓；2->海外仓")
    private String warehouseType;

}
