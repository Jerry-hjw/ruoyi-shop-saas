package com.ruoyi.pos.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author haojun.wu
 */
@Data
public class PosStockAdjustModel {

    @ApiModelProperty(value = "调节单号", example = "1")
    private Long adjustId;

    @ApiModelProperty(value = "审批时间", example = "2021-08-12 13:50:55")
    private String judgeAdjustTime;

    @ApiModelProperty(value = "调节时间", example = "2021-08-12 13:50:55")
    private String adjustTime;

    @ApiModelProperty(value = "调节商品数量")
    private Integer adjustProductNumber;

    @ApiModelProperty(value = "子仓库", example = "")
    private String warehouseSubName;

}
