package com.ruoyi.pos.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * RFID
 * @author zhengyu
 */
@Data
public class PosPrintRfidModel {

    @ApiModelProperty(value = "打印内容")
    private String content;

    @ApiModelProperty(value = "rfid")
    private String rfid;

    @ApiModelProperty(value = "打印状态")
    private String printStatus;

    @ApiModelProperty(value = "响应信息")
    private String responseMessage;

}
