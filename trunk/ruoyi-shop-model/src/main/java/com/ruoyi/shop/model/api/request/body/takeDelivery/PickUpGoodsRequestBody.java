package com.ruoyi.shop.model.api.request.body.takeDelivery;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;

public class PickUpGoodsRequestBody extends RequestBody {

    @ApiModelProperty(value = "提货编号", example = "3199a5fefbd94f97b7ef667d161f35d5")
    private String pickUpSn;

    @ApiModelProperty(value = "证件类型", example = "0")
    private Integer idType;

    @ApiModelProperty(value = "姓名", example = "__REDACTED_NAME__")
    private String idName;

    @ApiModelProperty(value = "证件号", example = "440528188502157745")
    private String idNumber;

    public String getPickUpSn() {
        return pickUpSn;
    }

    public void setPickUpSn(String pickUpSn) {
        this.pickUpSn = pickUpSn;
    }

    public Integer getIdType() {
        return idType;
    }

    public void setIdType(Integer idType) {
        this.idType = idType;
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

}
