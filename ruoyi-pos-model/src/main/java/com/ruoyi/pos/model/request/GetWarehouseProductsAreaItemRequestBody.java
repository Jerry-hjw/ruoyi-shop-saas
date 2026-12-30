package com.ruoyi.pos.model.request;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class GetWarehouseProductsAreaItemRequestBody extends RequestBody {
    @ApiModelProperty(value = "主仓库id")
    private Long warehouseId;

    @ApiModelProperty(value = "子仓库ID")
    private Long subWarehouseId;

    @ApiModelProperty(value = "每页数量", example = "6", required = true)
    private Integer pageSize;

    @ApiModelProperty(value = "当前页码", example = "1", required = true)
    private Integer currentPage;

    @ApiModelProperty(value = "更新时间", example = "YYYY-MM-DD HH:mm:ss", required = true)
    private String updateTime;
}
