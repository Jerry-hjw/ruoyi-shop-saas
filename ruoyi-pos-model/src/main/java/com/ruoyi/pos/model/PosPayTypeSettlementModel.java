package com.ruoyi.pos.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class PosPayTypeSettlementModel {

    @ApiModelProperty(value = "支付方式")
    private Integer payType;

    @ApiModelProperty(value = "支付方式名称")
    private String payTypeName;

    @ApiModelProperty(value = "总金额")
    private BigDecimal totalAmount;

    @ApiModelProperty(value = "总笔数")
    private Long totalCount;

    @ApiModelProperty(value = "MOP总金额")
    private BigDecimal totalAmountMop;

    @ApiModelProperty(value = "HKD总金额")
    private BigDecimal totalAmountHkd;

}
