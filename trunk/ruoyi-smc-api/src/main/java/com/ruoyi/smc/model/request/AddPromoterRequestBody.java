package com.ruoyi.smc.model.request;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class AddPromoterRequestBody extends RequestBody {

    @ApiModelProperty(value = "手机号",example = "10086", required = true)
    private String phone;

    @ApiModelProperty(value = "区号",example = "86", required = true)
    private String areaCode;

    @ApiModelProperty(value = "验证码",example = "666666", required = true)
    private String smsCode;

    @ApiModelProperty(value = "姓名",example = "小明", required = true)
    private String name;

}
