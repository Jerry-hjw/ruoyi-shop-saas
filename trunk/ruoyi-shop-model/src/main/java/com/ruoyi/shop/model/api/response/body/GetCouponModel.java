package com.ruoyi.shop.model.api.response.body;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
@ApiModel
public class GetCouponModel {

    @ApiModelProperty(value = "优惠券ID")
    private Long id;

    @ApiModelProperty(value = "优惠券类型")
    private Integer type;

    @ApiModelProperty(value = "优惠券名称")
    private String name;

    @ApiModelProperty(value = "优惠券折扣类型（0满减；1满件）")
    private Integer discountType;

    @ApiModelProperty(value = "详细信息")
    private String detail;

    @ApiModelProperty(value = "开始使用时间")
    private String startTime;

    @ApiModelProperty(value = "结束使用时间")
    private String endTime;

    @ApiModelProperty(value = "金额")
    private String amount;

    @ApiModelProperty(value = "使用门槛")
    private String minPoint;

    @ApiModelProperty(value = "分类ID数组")
    private Long[] categoryIdArray;

    @ApiModelProperty(value = "商品ID数组")
    private Long[] productIdArray;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getDiscountType() {
        return discountType;
    }

    public void setDiscountType(Integer discountType) {
        this.discountType = discountType;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDetail() {
        return detail;
    }

    public void setDetail(String detail) {
        this.detail = detail;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public String getAmount() {
        return amount;
    }

    public void setAmount(String amount) {
        this.amount = amount;
    }

    public String getMinPoint() {
        return minPoint;
    }

    public void setMinPoint(String minPoint) {
        this.minPoint = minPoint;
    }

    public Long[] getCategoryIdArray() {
        return categoryIdArray;
    }

    public void setCategoryIdArray(Long[] categoryIdArray) {
        this.categoryIdArray = categoryIdArray;
    }

    public Long[] getProductIdArray() {
        return productIdArray;
    }

    public void setProductIdArray(Long[] productIdArray) {
        this.productIdArray = productIdArray;
    }
}
