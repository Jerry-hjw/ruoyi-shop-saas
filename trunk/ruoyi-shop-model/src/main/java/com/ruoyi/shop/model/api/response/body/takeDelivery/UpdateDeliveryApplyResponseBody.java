package com.ruoyi.shop.model.api.response.body.takeDelivery;

import com.ruoyi.model.domain.ErpTakeAreaChild;
import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class UpdateDeliveryApplyResponseBody extends ResponseBody {
    @ApiModelProperty(value = "总价格")
    private BigDecimal totalAmount;

    @ApiModelProperty(value = "商品列表")
    private List<OrderGoodsModel> goodsModelList;

    @ApiModelProperty(value = "证件类型")
    private List<Map<String, Object>> typeEnums;

    @ApiModelProperty(value = "提货人姓名")
    private String name;

    @ApiModelProperty(value = "提货人手机号")
    private String phone;

    @ApiModelProperty(value = "提货人区号")
    private String areaCode;

    @ApiModelProperty(value = "回显证件类型")
    private Integer type;

    @ApiModelProperty(value = "证件类型name")
    private String typeName;

    @ApiModelProperty(value = "证件号码")
    private String number;

    @ApiModelProperty(value = "回显提货点")
    private String point;

    @ApiModelProperty(value = "提货地区")
    private String area;

    @ApiModelProperty(value = "具体提货点")
    private List<ErpTakeAreaChild> areaChildList;

    @ApiModelProperty(value = "提货点id")
    private Long pointId;

    @ApiModelProperty(value = "提货地图")
    private String map;

    @ApiModelProperty(value = "提货人类型")
    private Integer takeType;

    @ApiModelProperty(value = "提货人类型")
    private String takeTypeText;

    @ApiModelProperty(value = "实名证件类型")
    private Integer certificateType;

    @ApiModelProperty(value = "实名证件类型")
    private String typeText;

    @ApiModelProperty(value = "实名证件姓名")
    private String certificateName;

    @ApiModelProperty(value = "实名证件号码")
    private String certificateNumber;

    @ApiModelProperty(value = "预计提货时间")
    private String date;

    @ApiModelProperty(value = "具体提货地点")
    private String detailArea;

    @ApiModelProperty(value = "商品是否已出仓")
    private boolean isStockOut;

    @ApiModelProperty(value = "客户手机号")
    private String memberPhone;

    @ApiModelProperty(value = "客户区号")
    private String memberAreaCode;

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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public String getPoint() {
        return point;
    }

    public void setPoint(String point) {
        this.point = point;
    }

    public String getTypeName() {
        return typeName;
    }

    public void setTypeName(String typeName) {
        this.typeName = typeName;
    }

    public Long getPointId() {
        return pointId;
    }

    public void setPointId(Long pointId) {
        this.pointId = pointId;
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

    public String getTypeText() {
        return typeText;
    }

    public void setTypeText(String typeText) {
        this.typeText = typeText;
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

    public Integer getTakeType() {
        return takeType;
    }

    public void setTakeType(Integer takeType) {
        this.takeType = takeType;
    }

    public String getTakeTypeText() {
        return takeTypeText;
    }

    public void setTakeTypeText(String takeTypeText) {
        this.takeTypeText = takeTypeText;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getDetailArea() {
        return detailArea;
    }

    public void setDetailArea(String detailArea) {
        this.detailArea = detailArea;
    }

    public boolean isStockOut() {
        return isStockOut;
    }

    public void setStockOut(boolean stockOut) {
        isStockOut = stockOut;
    }

    public String getMemberPhone() {
        return memberPhone;
    }

    public void setMemberPhone(String memberPhone) {
        this.memberPhone = memberPhone;
    }

    public String getMemberAreaCode() {
        return memberAreaCode;
    }

    public void setMemberAreaCode(String memberAreaCode) {
        this.memberAreaCode = memberAreaCode;
    }

    public String getAreaCode() {
        return areaCode;
    }

    public void setAreaCode(String areaCode) {
        this.areaCode = areaCode;
    }
}
