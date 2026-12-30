package com.ruoyi.pos.model.request;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class GetMemberProfileByPosRequestBody extends RequestBody {

    @ApiModelProperty(value = "区号", example = "86",required = true)
    private String areaCode;

    @ApiModelProperty(value = "手机号", example = "10086",required = true)
    private String phone;

    @ApiModelProperty(value = "短信验证码", example = "123456",required = true)
    private String smsCode;

}
