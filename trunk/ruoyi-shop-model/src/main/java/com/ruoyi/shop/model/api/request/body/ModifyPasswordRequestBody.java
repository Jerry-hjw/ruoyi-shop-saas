package com.ruoyi.shop.model.api.request.body;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;

public class ModifyPasswordRequestBody extends RequestBody {

    /** 旧密码 */
    @ApiModelProperty(value = "旧密码",example = "Aa123456")
    private String oldPassword;

    /** 新密码 */
    @ApiModelProperty(value = "新密码",example = "123456")
    private String newPassword;

    public String getOldPassword() {
        return oldPassword;
    }

    public void setOldPassword(String oldPassword) {
        this.oldPassword = oldPassword;
    }

    public String getNewPassword() {
        return newPassword;
    }

    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }
}
