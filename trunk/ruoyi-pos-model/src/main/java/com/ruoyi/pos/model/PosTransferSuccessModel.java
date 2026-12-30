package com.ruoyi.pos.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class PosTransferSuccessModel {
    @ApiModelProperty(value = "调拨单号", example = "127")
    private Long id;

    @ApiModelProperty(value = "调拨时间", example = "2021-09-09 14:20:30")
    private String transferTime;

    @ApiModelProperty(value = "调出仓库", example = "海外仓")
    private String fromWarehouse;

    @ApiModelProperty(value = "调入仓库", example = "香港海外仓")
    private String toWarehouse;

    @ApiModelProperty(value = "商品数量", example = "2")
    private Integer amount;

    @ApiModelProperty(value = "调出子仓库", example = "默认子仓库")
    private String fromSubWarehouse;

    @ApiModelProperty(value = "调入子仓库", example = "默认子仓库")
    private String toSubWarehouse;

}
