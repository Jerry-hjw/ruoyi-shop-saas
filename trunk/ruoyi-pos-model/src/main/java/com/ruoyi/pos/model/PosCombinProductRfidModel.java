package com.ruoyi.pos.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class PosCombinProductRfidModel {

    @ApiModelProperty(value = "商品ID")
    private Long warehouseProductId;

    @ApiModelProperty(value = "组装或拆装或替换类型",example = "Assembly:组装，Disassembly:拆装,Replace:替换")
    private String type;

    @ApiModelProperty(value = "组装或拆装或删除时更新时间")
    private String assemblyOrDisassemblyTime;

    @ApiModelProperty(value = "单品商品列表")
    private List<PosSingleProductRfidModel> posSingleProductRfidModelList;

}
