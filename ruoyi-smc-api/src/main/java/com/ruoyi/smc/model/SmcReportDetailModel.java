package com.ruoyi.smc.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class SmcReportDetailModel {
    @ApiModelProperty(value = "报表ID",example = "1")
    private Long id;

    @ApiModelProperty(value = "编号",example = "1")
    private String settleSn;

    @ApiModelProperty(value = "月结月份",example = "202201")
    private Integer settleMonth;

    @ApiModelProperty(value = "加盟商类型",example = "1")
    private Integer type;

    @ApiModelProperty(value = "所属区域",example = "澳门")
    private String belongArea;

    @ApiModelProperty(value = "基本分润比例")
    private BigDecimal basicRatio;

    @ApiModelProperty(value = "超额分润比例")
    private BigDecimal superRatio;

    @ApiModelProperty(value = "订单金额",example = "8848.00")
    private BigDecimal orderAmount;

    @ApiModelProperty(value = "结算金额", example = "10086")
    private BigDecimal settleAmount;

}
