package com.ruoyi.shop.model.api.request.body.takeDelivery;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;

public class GetPickUpRecordDetailRequestBody extends RequestBody {
    @ApiModelProperty(value = "提货记录编号", example = "d26cb5809b2340b98205bc46b4b32919")
    private String pickUpSn;

    @ApiModelProperty(value = "提货id", example = "1")
    private Long id;

    public String getPickUpSn() {
        return pickUpSn;
    }

    public void setPickUpSn(String pickUpSn) {
        this.pickUpSn = pickUpSn;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
}
