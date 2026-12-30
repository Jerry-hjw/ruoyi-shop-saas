package com.ruoyi.smc.model.request;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class LoginRequestBody extends RequestBody {

    @ApiModelProperty(value = "手机号",example = "10086", required = true)
    private String phone;

    @ApiModelProperty(value = "密码",example = "Aa123456", required = true)
    private String password;

    @ApiModelProperty(value = "区号",example = "86", required = true)
    private String areaCode;

    @ApiModelProperty(value = "设备类型",example = "1-iOS,2-Android", required = true)
    private int deviceType;

    @ApiModelProperty(value = "设备token",example = "Aa123456")
    private String deviceToken;

    @ApiModelProperty(value = "是否为Google FCM 推送",example = "0-否， 1-是", required = true)
    private int isGooglePlay;

}
