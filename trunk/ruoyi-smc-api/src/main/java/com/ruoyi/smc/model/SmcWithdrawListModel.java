package com.ruoyi.smc.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class SmcWithdrawListModel {

    @ApiModelProperty(value = "记录ID")
    private Long id;

    @ApiModelProperty(value = "提现状态（0待审核 1待转账 2已转账 3已拒绝）")
    private Integer status;

    @ApiModelProperty(value = "手续费")
    private BigDecimal withdrawCharge;

    @ApiModelProperty(value = "到账金额")
    private BigDecimal arrivalAmount;

    @ApiModelProperty(value = "提现金额")
    private BigDecimal withdrawAmount;

    @ApiModelProperty(value = "提现时间")
    private String withdrawTime;
}
