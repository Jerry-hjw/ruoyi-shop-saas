package com.ruoyi.smc.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class SmcMemberStatisticsModel {

    @ApiModelProperty(value = "会员ID",example = "1")
    private Long id;

    @ApiModelProperty(value = "名称",example = "1")
    private String name;

    @ApiModelProperty(value = "会员身份",example = "1-普通会员 2-分销商 3-加盟商")
    private Integer memberType;

    @ApiModelProperty(value = "区号",example = "1")
    private String areaCode;

    @ApiModelProperty(value = "电话号码",example = "1")
    private String phone;

    @ApiModelProperty(value = "订单总额",example = "1")
    private BigDecimal orderAmount;

    @ApiModelProperty(value = "订单总数",example = "1")
    private Integer orderCount;

    @ApiModelProperty(value = "佣金",example = "1")
    private BigDecimal commission;

    @ApiModelProperty(value = "注册时间",example = "1")
    private String createDateTime;
}
