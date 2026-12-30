package com.ruoyi.shop.model.api.request.body;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;

public class SendForgetPasswordVerificationCodeRequestBody extends RequestBody {

    /** 手机号 */
    @ApiModelProperty(value = "手机号",example = "10086")
    private String phone;

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}
