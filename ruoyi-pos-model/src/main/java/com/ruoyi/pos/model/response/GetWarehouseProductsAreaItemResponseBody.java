package com.ruoyi.pos.model.response;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.pos.model.WarehouseProductsAreaItemModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class GetWarehouseProductsAreaItemResponseBody extends ResponseBody {
    @ApiModelProperty(value = "总条数")
    private Long totalNumber;

    @ApiModelProperty(value = "区域表数据")
    private List<WarehouseProductsAreaItemModel> warehouseProductsAreaItemModels;
}
