package com.ruoyi.pos.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author haojun.wu
 */
@Data
public class PosAdjustRfidModel {

    @ApiModelProperty(value = "rfid")
    private String rfid;

    @ApiModelProperty(value = "备注")
    private String remark;

}


