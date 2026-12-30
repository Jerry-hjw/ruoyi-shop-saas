package com.ruoyi.shop.model.api.request.body;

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

}
