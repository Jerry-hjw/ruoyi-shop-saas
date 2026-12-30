package com.ruoyi.smc.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class SmcPromoterStatisticsModel {
    @ApiModelProperty(value = "销售员ID",example = "")
    private String id;

    @ApiModelProperty(value = "会员ID",example = "1")
    private Long memberId;

    @ApiModelProperty(value = "区号",example = "1")
    private String areaCode;

    @ApiModelProperty(value = "电话号码",example = "1")
    private String phone;

    @ApiModelProperty(value = "会员名称")
    private String name;

    @ApiModelProperty(value = "帐号状态", example= "0->未认证；1->已认证(正常状态);2->禁用状态")
    private Integer status;

    @ApiModelProperty(value = "订单总额",example = "1")
    private BigDecimal orderAmount;

    @ApiModelProperty(value = "订单总数",example = "1")
    private Integer orderCount;

    @ApiModelProperty(value = "佣金",example = "1")
    private BigDecimal commission;

    @ApiModelProperty(value = "创建时间")
    private String createDateTime;
}
