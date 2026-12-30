package com.ruoyi.pos.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author haojun.wu
 */
@Data
public class PosWarehouseModel {

    @ApiModelProperty(value = "仓库ID", example = "1")
    private Long warehouseId;

    @ApiModelProperty(value = "仓库名", example = "海外仓")
    private String warehouseName;

    @ApiModelProperty(value = "仓库类型（0->保税仓；1->国内仓；2->海外仓）")
    private Integer warehouseType;

    @ApiModelProperty(value = "子仓库 List", example = "1")
    private List<PosWarehouseSubModel> warehouseSubModelList;

}
