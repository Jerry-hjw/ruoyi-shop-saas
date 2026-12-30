package com.ruoyi.shop.model.api.response.body.order;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@ApiModel
@Data
public class GetOrderListModel {

    @ApiModelProperty(value = "订单ID",example = "1")
    private Long id;

    @ApiModelProperty(value = "状态",example = "1")
    private Integer status;

    @ApiModelProperty(value = "创建时间",example = "2020-03-09 16:25:04")
    private String createTime;

    @ApiModelProperty(value = "实际支付价格",example = "8848.00")
    private String payAmount;

    @ApiModelProperty(value = "总购买数量",example = "1")
    private Long totalCount;

    @ApiModelProperty(value = "商品信息")
    private List<GetOrderListProductModel> getOrderListProductModels;

    @ApiModelProperty(value = "退款类型")
    private Integer refundType;

    @ApiModelProperty(value = "是否超时")
    private boolean isTimeOut;

    @ApiModelProperty(value = "退款是否成功")
    private boolean isRefund;

    private Integer commentStatus;

    private Integer billType;

    @ApiModelProperty(value = "支付类型")
    private Integer payType;

    @ApiModelProperty(value = "仓库类型")
    private Integer warehouseType;

    @ApiModelProperty(value = "汇款单号",example = "123456")
    private String remittanceOrderNo;

    @ApiModelProperty(value = "是否已提货")
    private boolean isPickUp;

    @ApiModelProperty(value = "签收状态")
    private Integer signStatus;

    @ApiModelProperty(value = "订单ID",example = "1")
    private Long shopTakeDeliveryMaxId;

    @ApiModelProperty(value = "退款状态")
    private Integer refundStatus;

    @ApiModelProperty(value = "汇款人姓名")
    private String remittanceBankAccount;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public String getPayAmount() {
        return payAmount;
    }

    public void setPayAmount(String payAmount) {
        this.payAmount = payAmount;
    }

    public Long getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(Long totalCount) {
        this.totalCount = totalCount;
    }

    public List<GetOrderListProductModel> getGetOrderListProductModels() {
        return getOrderListProductModels;
    }

    public void setGetOrderListProductModels(List<GetOrderListProductModel> getOrderListProductModels) {
        this.getOrderListProductModels = getOrderListProductModels;
    }

    public Integer getRefundType() {
        return refundType;
    }

    public void setRefundType(Integer refundType) {
        this.refundType = refundType;
    }

    public boolean isTimeOut() {
        return isTimeOut;
    }

    public void setTimeOut(boolean timeOut) {
        isTimeOut = timeOut;
    }

    public boolean isRefund() {
        return isRefund;
    }

    public void setRefund(boolean refund) {
        isRefund = refund;
    }

    public boolean isPickUp() {
        return isPickUp;
    }

    public void setPickUp(boolean pickUp) {
        isPickUp = pickUp;
    }
}
