package com.ruoyi.pos.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class PosCouponModel {

    @ApiModelProperty(value = "领取记录ID")
    private Long id;

    @ApiModelProperty(value = "优惠券ID")
    private Long couponId;

    @ApiModelProperty(value = "优惠券名称")
    private String name;

    @ApiModelProperty(value = "金额")
    private BigDecimal amount;

    @ApiModelProperty(value = "使用门槛", example = "0表示无门槛")
    private BigDecimal minPoint;

    @ApiModelProperty(value = "開始時間")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;

    @ApiModelProperty(value = "結束時間")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;

    @ApiModelProperty(value = "优惠类型", example = "0->固定面值满减；1->满件折 2->满额折")
    private Integer discountType;

    @ApiModelProperty(value = "使用类型", example = "0->全场通用；1->指定分类；2->指定商品；3->指定品牌")
    private Integer useType;

    @ApiModelProperty(value = "备注")
    private String note;

    @ApiModelProperty(value = "指定商品/分类/品牌")
    private String details;

    @ApiModelProperty(value = "优惠总金额")
    private BigDecimal discountAmount;

}
