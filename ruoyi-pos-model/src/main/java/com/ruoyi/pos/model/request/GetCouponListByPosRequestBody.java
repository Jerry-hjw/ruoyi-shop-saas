package com.ruoyi.pos.model.request;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class GetCouponListByPosRequestBody extends RequestBody {

    @ApiModelProperty(value = "RFID编码列表")
    private String[] rfidList;

    @ApiModelProperty(value = "区号", example = "86")
    private String areaCode;

    @ApiModelProperty(value = "手机号", example = "10086")
    private String phone;

}
