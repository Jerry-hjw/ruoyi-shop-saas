package com.ruoyi.pos.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author haojun.wu
 */
@Data
public class PosStockCheckingRfidModel {

    @ApiModelProperty(value = "rfid")
    private String rfid;

    @ApiModelProperty(value = "商品编码")
    private String productSn;

    @ApiModelProperty(value = "商品ID")
    private Long productId;

    @ApiModelProperty(value = "规格ID")
    private Long specId;

    @ApiModelProperty(value = "进仓时间", example = "2021-08-12 13:50:55")
    private String stockInTime;

    @ApiModelProperty(value = "更新时间", example = "2021-08-12 13:50:55")
    private String updateTime;

}
