package com.ruoyi.shop.model.api.response.body.coupon;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CouponByProductDetailModel {

    @ApiModelProperty(value = "ID")
    private Long id;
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
    @ApiModelProperty(value = "使用类型")
    private Integer useType;
    @ApiModelProperty(value = "是否可领取")
    private Integer flag;
    @ApiModelProperty(value = "限定名称")
    private String limitedName;
    @ApiModelProperty(value = "开始时间")
    private String startTime;
    @ApiModelProperty(value = "结束时间")
    private String endTime;

}
