package com.ruoyi.shop.model.api.request.body.takeDelivery;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import com.ruoyi.shop.model.api.response.body.takeDelivery.GoodsModel;
import io.swagger.annotations.ApiModelProperty;
import java.util.List;

public class SaveTakeRecordRequestBody extends RequestBody {
    @ApiModelProperty(value = "提货单id")
    private Long id;

    @ApiModelProperty(value = "订单id", example = "112")
    private Long orderId;

    @ApiModelProperty(value = "客户证件类型")
    private Integer idType;

    @ApiModelProperty(value = "客户证件号")
    private String idNumber;

    @ApiModelProperty(value = "客户证件姓名")
    private String idName;

    @ApiModelProperty(value = "总数量")
    private Integer totalNum;

    @ApiModelProperty(value = "商品列表")
    List<GoodsModel> newGoodsList;

    @ApiModelProperty(value = "提货点")
    private String pickUpPoint;

    @ApiModelProperty(value = "提货人手机号")
    private String pickUpPhone;

    @ApiModelProperty(value = "提货人区号")
    private String pickUpAreaCode;

    @ApiModelProperty(value = "提货人类型")
    private Integer takeType;

    @ApiModelProperty(value = "预计提货时间")
    private String date;

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public Integer getIdType() {
        return idType;
    }

    public void setIdType(Integer idType) {
        this.idType = idType;
    }

    public String getIdNumber() {
        return idNumber;
    }

    public void setIdNumber(String idNumber) {
        this.idNumber = idNumber;
    }

    public String getIdName() {
        return idName;
    }

    public void setIdName(String idName) {
        this.idName = idName;
    }

    public List<GoodsModel> getNewGoodsList() {
        return newGoodsList;
    }

    public void setNewGoodsList(List<GoodsModel> newGoodsList) {
        this.newGoodsList = newGoodsList;
    }

    public Integer getTotalNum() {
        return totalNum;
    }

    public void setTotalNum(Integer totalNum) {
        this.totalNum = totalNum;
    }

    public String getPickUpPoint() {
        return pickUpPoint;
    }

    public void setPickUpPoint(String pickUpPoint) {
        this.pickUpPoint = pickUpPoint;
    }

    public String getPickUpPhone() {
        return pickUpPhone;
    }

    public void setPickUpPhone(String pickUpPhone) {
        this.pickUpPhone = pickUpPhone;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getTakeType() {
        return takeType;
    }

    public void setTakeType(Integer takeType) {
        this.takeType = takeType;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getPickUpAreaCode() {
        return pickUpAreaCode;
    }

    public void setPickUpAreaCode(String pickUpAreaCode) {
        this.pickUpAreaCode = pickUpAreaCode;
    }
}
