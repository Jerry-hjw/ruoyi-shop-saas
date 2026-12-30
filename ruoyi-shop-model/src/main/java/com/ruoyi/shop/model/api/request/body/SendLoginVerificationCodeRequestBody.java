package com.ruoyi.shop.model.api.request.body;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class SendLoginVerificationCodeRequestBody extends RequestBody {

    /** 手机号 */
    @ApiModelProperty(value = "手机号",example = "10086")
    private String phone;

    /** 区号 */
    @ApiModelProperty(value = "区号",example = "10086")
    private String areaCode;

    /** 功能类型 */
    @ApiModelProperty(value = "功能类型",example = "0：登录 1：注册 2：忘记密码 3：pos机验证会员信息")
    private Integer type;

}
