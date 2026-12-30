package com.ruoyi.pos.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * RFID
 * @author zhengyu
 */
@Data
public class PosRfidModel {


    @ApiModelProperty(value = "RFID")
    private String rfid;

    @ApiModelProperty(value = "商品编号")
    private String productSn;

    @ApiModelProperty(value = "进仓时间 YYYY-MM-DD HH:mm:ss")
    private String inTime;

    @ApiModelProperty(value = "货位号")
    private String itemNo;

    public PosRfidModel() {
    }

    public PosRfidModel(String rfid, String inTime) {
        this.rfid = rfid;
        this.inTime = inTime;
    }
}
