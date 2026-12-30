package com.ruoyi.shop.model.api.response.body.takeDelivery;

import io.swagger.annotations.ApiModelProperty;

import java.util.List;

public class TakeRecordModel {
    @ApiModelProperty(value = "id")
    private Long id;

    @ApiModelProperty(value = "创建时间")
    private String createTime;

    @ApiModelProperty(value = "提货人")
    private String pickName;

    @ApiModelProperty(value = "身份证号")
    private String idNumber;

    @ApiModelProperty(value = "自提地址")
    private String area;

    @ApiModelProperty(value = "提货时间")
    private String pickTime;

    @ApiModelProperty(value = "商品信息")
    private List<GoodsModel> goodsModelList;

    @ApiModelProperty(value = "提货状态")
    private String status;

    @ApiModelProperty(value = "提货编号")
    private String pickUpSn;

    @ApiModelProperty(value = "二维码超时时间")
    private String timeOut;

    @ApiModelProperty(value = "自提点联系电话")
    private String phone;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public String getPickName() {
        return pickName;
    }

    public void setPickName(String pickName) {
        this.pickName = pickName;
    }

    public String getIdNumber() {
        return idNumber;
    }

    public void setIdNumber(String idNumber) {
        this.idNumber = idNumber;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public String getPickTime() {
        return pickTime;
    }

    public void setPickTime(String pickTime) {
        this.pickTime = pickTime;
    }

    public List<GoodsModel> getGoodsModelList() {
        return goodsModelList;
    }

    public void setGoodsModelList(List<GoodsModel> goodsModelList) {
        this.goodsModelList = goodsModelList;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPickUpSn() {
        return pickUpSn;
    }

    public void setPickUpSn(String pickUpSn) {
        this.pickUpSn = pickUpSn;
    }

    public String getTimeOut() {
        return timeOut;
    }

    public void setTimeOut(String timeOut) {
        this.timeOut = timeOut;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}
