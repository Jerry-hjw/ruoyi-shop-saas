package com.ruoyi.pos.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author haojun.wu
 */
@Data
public class PosWarehouseSubModel {

    @ApiModelProperty(value = "子仓库ID", example = "1")
    private Long warehouseSubId;

    @ApiModelProperty(value = "子仓库名", example = "澳门海外子仓")
    private String warehouseSubName;

}
