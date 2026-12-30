package com.ruoyi.pos.model.request;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * GetStockAdjustListRequestBody
 *
 * @author haojun.wu
 */
@Data
public class GetStockAdjustListRequestBody extends RequestBody {

    @ApiModelProperty(value = "每页数量", example = "6")
    private Integer pageSize;

    @ApiModelProperty(value = "当前页码", example = "1")
    private Integer currentPage;

    @ApiModelProperty(value = "调节单号（可选）", example = "1")
    private Long adjustId;

    @ApiModelProperty(value = "查询时间", example = "2021-09-15")
    private String date;

}
