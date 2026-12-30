package com.ruoyi.smc.model.request;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ForgetPasswordRequestBody  extends RequestBody {

    /** 手机号 */
    @ApiModelProperty(value = "手机号",example = "10086", required = true)
    private String phone;

    /** 密码 */
    @ApiModelProperty(value = "密码",example = "Aa123456", required = true)
    private String password;

    /** 验证码 */
    @ApiModelProperty(value = "验证码",example = "4396", required = true)
    private String smsCode;

    /** 区号 */
    @ApiModelProperty(value = "区号",example = "86", required = true)
    private String areaCode;

}
