package com.ruoyi.smc.model.request;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ChangePasswordRequestBody extends RequestBody {

    /** 旧密码 */
    @ApiModelProperty(value = "旧密码",example = "Aa123456", required = true)
    private String oldPassword;

    /** 新密码 */
    @ApiModelProperty(value = "新密码",example = "123456", required = true)
    private String newPassword;
}
