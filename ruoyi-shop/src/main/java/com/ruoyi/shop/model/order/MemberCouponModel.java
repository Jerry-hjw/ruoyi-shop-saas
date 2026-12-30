package com.ruoyi.shop.model.order;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class MemberCouponModel {

    @ApiModelProperty(value = "优惠券ID")
    private Long couponId;

    @ApiModelProperty(value = "用户优惠券ID")
    private Long memberCouponId;

    @ApiModelProperty(value = "优惠券类型")
    private Integer type;

    @ApiModelProperty(value = "优惠券名称")
    private String name;

    @ApiModelProperty(value = "金额")
    private BigDecimal amount;

    @ApiModelProperty(value = "使用门槛")
    private BigDecimal minPoint;

    @ApiModelProperty(value = "优惠类型")
    private Integer discountType;

    @ApiModelProperty(value = "限定名称")
    private String limitedName;

    @ApiModelProperty(value = "开始时间")
    private Long startTime;

    @ApiModelProperty(value = "结束时间")
    private Long endTime;

    @ApiModelProperty(value = "使用类型")
    private Integer useType;

}
