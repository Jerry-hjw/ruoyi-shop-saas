package com.ruoyi.smc.model.request;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class SendLoginVerificationCodeRequestBody extends RequestBody {

    /** 手机号 */
    @ApiModelProperty(value = "手机号",example = "10086", required = true)
    private String phone;

    /** 区号 */
    @ApiModelProperty(value = "区号",example = "86", required = true)
    private String areaCode;

    /** 功能类型 */
    @ApiModelProperty(value = "功能类型",example = "0：登录 2：忘记密码", required = true)
    private Integer type;

}
