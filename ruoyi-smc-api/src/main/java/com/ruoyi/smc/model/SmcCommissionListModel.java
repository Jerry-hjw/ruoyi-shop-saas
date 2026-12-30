package com.ruoyi.smc.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class SmcCommissionListModel {

    @ApiModelProperty(value = "记录ID")
    private Long id;

    @ApiModelProperty(value = "分销商ID")
    private Long distributorId;

    @ApiModelProperty(value = "项目（0=>交易收款，1=>交易分润，2=>交易税费，3=>运费，4=>解冻，5=>利润体现，6=>冻结，7=>贷款，8=>税费退回，9=>分润退回，10=>贷款退回，11=>运费退回，12=>提现退回）")
    private Integer project;

    @ApiModelProperty(value = "存入金额")
    private BigDecimal depositedAmount;

    @ApiModelProperty(value = "支出金额")
    private BigDecimal withdrawAmount;

    @ApiModelProperty(value = "分销商利润状态（0收入、1支出）")
    private Integer status;

    @ApiModelProperty(value = "创建时间")
    private String createTime;

    @ApiModelProperty(value = "原始单编号")
    private String originalNo;

    @ApiModelProperty(value = "账户调整附言")
    private String remark;

    @ApiModelProperty(value = "账户调整审核时间")
    private String approveTime;
}
