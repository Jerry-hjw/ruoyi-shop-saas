package com.ruoyi.smc.model.request;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class SmsLoginRequestBody extends RequestBody {

    /** 手机号 */
    @ApiModelProperty(value = "手机号",example = "10086")
    private String phone;

    /** 验证码 */
    @ApiModelProperty(value = "验证码",example = "4396")
    private String smsCode;

    /** 区号 */
    @ApiModelProperty(value = "区号",example = "86")
    private String areaCode;

    @ApiModelProperty(value = "设备类型",example = "1-iOS,2-Android", required = true)
    private int deviceType;

    @ApiModelProperty(value = "设备token",example = "Aa123456")
    private String deviceToken;

    @ApiModelProperty(value = "是否为Google FCM 推送",example = "0-否， 1-是", required = true)
    private int isGooglePlay;

}