package com.ruoyi.pos.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author haojun.wu
 */
@Data
public class PosStockCheckModel {

    @ApiModelProperty(value = "盘点编号", example = "1")
    private Long checkId;

    @ApiModelProperty(value = "盘点开始时间", example = "2021-08-12 13:50:55")
    private String checkBeginTime;

    @ApiModelProperty(value = "盘点结束时间", example = "2021-08-12 13:55:55")
    private String checkEndTime;

    @ApiModelProperty(value = "仓库名称")
    private String warehouseName;

    @ApiModelProperty(value = "子仓库名称")
    private String warehouseSubName;

    @ApiModelProperty(value = "盘点单状态")
    private Integer checkStatus;

}
