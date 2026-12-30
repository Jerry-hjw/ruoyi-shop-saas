package com.ruoyi.shop.model.api.response.body.takeDelivery;

import com.ruoyi.model.domain.ErpTakeAreaChild;
import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class TakeDeliveryApplyResponseBody extends ResponseBody {

    @ApiModelProperty(value = "总价格")
    private BigDecimal totalAmount;

    @ApiModelProperty(value = "商品列表")
    private List<OrderGoodsModel> goodsModelList;

    @ApiModelProperty(value = "证件类型")
    private List<Map<String, Object>> typeEnums;

    @ApiModelProperty(value = "提货地区")
    private String area;

    @ApiModelProperty(value = "具体提货点")
    private List<ErpTakeAreaChild> areaChildList;

    @ApiModelProperty(value = "提货地图")
    private String map;

    @ApiModelProperty(value = "实名证件类型")
    private Integer certificateType;

    @ApiModelProperty(value = "实名证件类型")
    private String typeText;

    @ApiModelProperty(value = "实名证件姓名")
    private String certificateName;

    @ApiModelProperty(value = "实名证件号码")
    private String certificateNumber;

    @ApiModelProperty(value = "日历初始化起始时间")
    private String starTime;

    @ApiModelProperty(value = "提货手机号")
    private String pickUpPhone;

    @ApiModelProperty(value = "提货区号")
    private String pickUpAreaCode;

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public List<OrderGoodsModel> getGoodsModelList() {
        return goodsModelList;
    }

    public void setGoodsModelList(List<OrderGoodsModel> goodsModelList) {
        this.goodsModelList = goodsModelList;
    }

    public List<Map<String, Object>> getTypeEnums() {
        return typeEnums;
    }

    public void setTypeEnums(List<Map<String, Object>> typeEnums) {
        this.typeEnums = typeEnums;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public List<ErpTakeAreaChild> getAreaChildList() {
        return areaChildList;
    }

    public void setAreaChildList(List<ErpTakeAreaChild> areaChildList) {
        this.areaChildList = areaChildList;
    }

    public String getMap() {
        return map;
    }

    public void setMap(String map) {
        this.map = map;
    }

    public Integer getCertificateType() {
        return certificateType;
    }

    public void setCertificateType(Integer certificateType) {
        this.certificateType = certificateType;
    }

    public String getCertificateName() {
        return certificateName;
    }

    public void setCertificateName(String certificateName) {
        this.certificateName = certificateName;
    }

    public String getCertificateNumber() {
        return certificateNumber;
    }

    public void setCertificateNumber(String certificateNumber) {
        this.certificateNumber = certificateNumber;
    }

    public String getTypeText() {
        return typeText;
    }

    public void setTypeText(String typeText) {
        this.typeText = typeText;
    }

    public String getStarTime() {
        return starTime;
    }

    public void setStarTime(String starTime) {
        this.starTime = starTime;
    }

    public String getPickUpPhone() {
        return pickUpPhone;
    }

    public void setPickUpPhone(String pickUpPhone) {
        this.pickUpPhone = pickUpPhone;
    }

    public String getPickUpAreaCode() {
        return pickUpAreaCode;
    }

    public void setPickUpAreaCode(String pickUpAreaCode) {
        this.pickUpAreaCode = pickUpAreaCode;
    }
}
