package com.ruoyi.shop.model.api.request.body;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class LoginRequestBody extends RequestBody {

    /** 手机号 */
    @ApiModelProperty(value = "手机号",example = "10086")
    private String phone;

    /** 密码 */
    @ApiModelProperty(value = "密码",example = "Aa123456")
    private String password;

    private String imageCode;

    private String uuid;

    /** 区号 */
    @ApiModelProperty(value = "区号",example = "86")
    private String areaCode;

}
