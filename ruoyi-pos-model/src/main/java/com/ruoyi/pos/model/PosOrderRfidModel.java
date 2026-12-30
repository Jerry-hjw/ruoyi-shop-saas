package com.ruoyi.pos.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PosOrderRfidModel {

    @ApiModelProperty(value = "RFID编码")
    private String rfid;

    @ApiModelProperty(value = "商品编号")
    private String productSn;

    @ApiModelProperty(value = "入仓时间")
    private String stockInTime;

    @ApiModelProperty(value = "货位号")
    private String itemNo;

}
