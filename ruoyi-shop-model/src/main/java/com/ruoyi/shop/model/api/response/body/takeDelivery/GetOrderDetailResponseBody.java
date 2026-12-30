package com.ruoyi.shop.model.api.response.body.takeDelivery;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;

import java.math.BigDecimal;
import java.util.List;

public class GetOrderDetailResponseBody extends ResponseBody {
    @ApiModelProperty(value = "订单id", example = "20")
    private Long orderId;

    @ApiModelProperty(value = "订单状态", example = "1")
    private Integer status;

    @ApiModelProperty(value = "下单时间", example = "2021-05-26 15:11:15")
    private String createTime;

    @ApiModelProperty(value = "支付方式", example = "2")
    private Integer payType;

    @ApiModelProperty(value = "支付金额", example = "88888.00")
    private BigDecimal payAmount;

    @ApiModelProperty(value = "客户编号", example = "11")
    private Long memberId;

    @ApiModelProperty(value = "证件类型", example = "0")
    private Integer idType;

    @ApiModelProperty(value = "姓名", example = "__REDACTED_NAME__")
    private Integer idName;

    @ApiModelProperty(value = "证件号", example = "440528188502157745")
    private String idNumber;

    @ApiModelProperty(value = "商品列表")
    private List<GoodsModel> goodsModelList;

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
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

    public Integer getPayType() {
        return payType;
    }

    public void setPayType(Integer payType) {
        this.payType = payType;
    }

    public BigDecimal getPayAmount() {
        return payAmount;
    }

    public void setPayAmount(BigDecimal payAmount) {
        this.payAmount = payAmount;
    }

    public Long getMemberId() {
        return memberId;
    }

    public void setMemberId(Long memberId) {
        this.memberId = memberId;
    }

    public Integer getIdType() {
        return idType;
    }

    public void setIdType(Integer idType) {
        this.idType = idType;
    }

    public Integer getIdName() {
        return idName;
    }

    public void setIdName(Integer idName) {
        this.idName = idName;
    }

    public String getIdNumber() {
        return idNumber;
    }

    public void setIdNumber(String idNumber) {
        this.idNumber = idNumber;
    }

    public List<GoodsModel> getGoodsModelList() {
        return goodsModelList;
    }

    public void setGoodsModelList(List<GoodsModel> goodsModelList) {
        this.goodsModelList = goodsModelList;
    }
}
