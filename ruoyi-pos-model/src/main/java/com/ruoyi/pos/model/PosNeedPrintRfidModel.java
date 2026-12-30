package com.ruoyi.pos.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class PosNeedPrintRfidModel {
    @ApiModelProperty(value = "打印内容")
    private String content;

    @ApiModelProperty(value = "商品编码")
    private String productCode;

    @ApiModelProperty(value = "rfid")
    private String rfid;
}
