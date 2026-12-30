package com.ruoyi.pos.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author haojun.wu
 */
@Data
public class PosStockAdjustRfidModel {

    @ApiModelProperty(value = "RFID编码")
    private String rfid;

    @ApiModelProperty(value = "商品编号")
    private String productSn;

    @ApiModelProperty(value = "进仓时间", example = "2021-08-12 13:50:55")
    private String stockInTime;

    @ApiModelProperty(value = "备注")
    private String remark;

    @ApiModelProperty(value = "货位号")
    private String itemNo;

}
