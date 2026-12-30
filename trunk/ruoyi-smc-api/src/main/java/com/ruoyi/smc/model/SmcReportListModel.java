package com.ruoyi.smc.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class SmcReportListModel {
    @ApiModelProperty(value = "报表ID",example = "1")
    private Long id;

    @ApiModelProperty(value = "编号",example = "1")
    private String settleSn;

    @ApiModelProperty(value = "月结月份",example = "202201")
    private Integer settleMonth;

    @ApiModelProperty(value = "订单金额",example = "8848.00")
    private BigDecimal orderAmount;

    @ApiModelProperty(value = "结算金额", example = "10086")
    private BigDecimal settleAmount;

}
