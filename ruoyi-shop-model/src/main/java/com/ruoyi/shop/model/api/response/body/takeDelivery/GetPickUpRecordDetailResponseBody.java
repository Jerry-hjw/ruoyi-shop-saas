package com.ruoyi.shop.model.api.response.body.takeDelivery;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

public class GetPickUpRecordDetailResponseBody extends ResponseBody {
    @ApiModelProperty(value = "提货记录id", example = "111")
    private Long id;

    @ApiModelProperty(value = "提货编号", example = "3199a5fefbd94f97b7ef667d161f35d5")
    private String pickUpSn;

    @ApiModelProperty(value = "操作员编号", example = "admin222")
    private String operator;

    @ApiModelProperty(value = "证件类型", example = "0")
    private Integer idType;

    @ApiModelProperty(value = "客户编号", example = "14")
    private Long memberId;

    @ApiModelProperty(value = "客户姓名", example = "小小")
    private String nickname;

    @ApiModelProperty(value = "客户手机号", example = "__REDACTED_PHONE__")
    private String phone;

    @ApiModelProperty(value = "提货手机号", example = "__REDACTED_PHONE__")
    private String pickUpPhone;

    @ApiModelProperty(value = "提货时间", example = "2021-05-26 12:45:34")
    private String pickUpTime;

    @ApiModelProperty(value = "姓名", example = "__REDACTED_NAME__")
    private String idName;

    @ApiModelProperty(value = "证件号", example = "440528188502157745")
    private String idNumber;

    @ApiModelProperty(value = "货物列表")
    private List<GoodsModel> goodsModelList;

    @ApiModelProperty(value = "订单编号", example = "20210531092012")
    private String orderSn;

    @ApiModelProperty(value = "下单时间", example = "2021-05-30 09:20:15")
    private String orderTime;

    @ApiModelProperty(value = "核销状态", example = "0")
    private Integer status;

    @ApiModelProperty(value = "提货网点")
    private String pickUpPoint;

    @ApiModelProperty(value = "提货网点id")
    private Long pickUpPointId;

    @ApiModelProperty(value = "申请提货时间")
    private String applyTime;

    @ApiModelProperty(value = "是否在支持手动输入身份证" , example = "false")
    private boolean isManualInput = false;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOperator() {
        return operator;
    }

    public void setOperator(String operator) {
        this.operator = operator;
    }

    public Integer getIdType() {
        return idType;
    }

    public void setIdType(Integer idType) {
        this.idType = idType;
    }

    public Long getMemberId() {
        return memberId;
    }

    public void setMemberId(Long memberId) {
        this.memberId = memberId;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getPickUpTime() {
        return pickUpTime;
    }

    public void setPickUpTime(String pickUpTime) {
        this.pickUpTime = pickUpTime;
    }

    public String getIdName() {
        return idName;
    }

    public void setIdName(String idName) {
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

    public String getOrderSn() {
        return orderSn;
    }

    public void setOrderSn(String orderSn) {
        this.orderSn = orderSn;
    }

    public String getOrderTime() {
        return orderTime;
    }

    public void setOrderTime(String orderTime) {
        this.orderTime = orderTime;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getPickUpPhone() {
        return pickUpPhone;
    }

    public void setPickUpPhone(String pickUpPhone) {
        this.pickUpPhone = pickUpPhone;
    }

    public String getPickUpSn() {
        return pickUpSn;
    }

    public void setPickUpSn(String pickUpSn) {
        this.pickUpSn = pickUpSn;
    }

    public String getPickUpPoint() {
        return pickUpPoint;
    }

    public void setPickUpPoint(String pickUpPoint) {
        this.pickUpPoint = pickUpPoint;
    }

    public Long getPickUpPointId() {
        return pickUpPointId;
    }

    public void setPickUpPointId(Long pickUpPointId) {
        this.pickUpPointId = pickUpPointId;
    }

    public String getApplyTime() {
        return applyTime;
    }

    public void setApplyTime(String applyTime) {
        this.applyTime = applyTime;
    }

    public boolean isManualInput() {
        return isManualInput;
    }

    public void setManualInput(boolean manualInput) {
        isManualInput = manualInput;
    }
}
