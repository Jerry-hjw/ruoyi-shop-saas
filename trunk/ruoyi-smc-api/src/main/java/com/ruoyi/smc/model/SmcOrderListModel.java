package com.ruoyi.smc.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class SmcOrderListModel {

    @ApiModelProperty(value = "订单ID",example = "1")
    private Long id;

    @ApiModelProperty(value = "订单编号",example = "00001")
    private String orderSn;

    @ApiModelProperty(value = "创建时间",example = "2020-03-09 16:25:04")
    private String createTime;

    @ApiModelProperty(value = "订单状态",example = "0进行中 1已完成 2已退款")
    private Integer status;

    @ApiModelProperty(value = "会员ID")
    private Long memberId;

    @ApiModelProperty(value = "会员账号名称")
    private String memberName;

    @ApiModelProperty(value = "手机号码", example = "10086")
    private String phone;

    @ApiModelProperty(value = "订单金额",example = "8848.00")
    private BigDecimal payAmount;

    @ApiModelProperty(value = "佣金等级",example = "1 - 一级, 2 - 二级")
    private Integer commissionLevel;

    @ApiModelProperty(value = "佣金",example = "100.00")
    private BigDecimal distributorProfit;
}
