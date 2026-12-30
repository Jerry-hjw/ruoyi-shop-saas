package com.ruoyi.smc.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class SmcReportOrderModel {

    @ApiModelProperty(value = "订单ID",example = "1")
    private Long id;

    @ApiModelProperty(value = "订单编号",example = "001")
    private String orderSn;

    @ApiModelProperty(value = "手机号码",example = "1")
    private String phone;

    @ApiModelProperty(value = "订单金额",example = "8848.00")
    private BigDecimal payAmount;

    @ApiModelProperty(value = "创建时间",example = "2020-03-09 16:25:04")
    private String createTime;

}
