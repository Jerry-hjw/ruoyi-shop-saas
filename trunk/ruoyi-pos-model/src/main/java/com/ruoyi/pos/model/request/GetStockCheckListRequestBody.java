package com.ruoyi.pos.model.request;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * GetStockCheckListRequestBody
 *
 * @author haojun.wu
 */
@Data
public class GetStockCheckListRequestBody extends RequestBody {

    @ApiModelProperty(value = "每页数量", example = "6")
    private Integer pageSize;

    @ApiModelProperty(value = "当前页码", example = "1")
    private Integer currentPage;

    @ApiModelProperty(value = "盘点状态（可选）", example = "1")
    private Integer checkStatus;

}
