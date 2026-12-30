package com.ruoyi.pos.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author haojun.wu
 */
@Data
public class PosStockCheckRfidModel {

    @ApiModelProperty(value = "rfid")
    private String rfid;

    @ApiModelProperty(value = "商品编号")
    private String productSn;

    @ApiModelProperty(value = "进仓时间", example = "2021-08-12 13:50:55")
    private String stockInTime;

    @ApiModelProperty(value = "是否已盘点")
    private Boolean isCheck;

    @ApiModelProperty(value = "货位号")
    private String itemNo;

}
