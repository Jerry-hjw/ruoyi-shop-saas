package com.ruoyi.shop.model.api.response.body;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;

public class LoginResponseBody extends ResponseBody {

    @ApiModelProperty(value = "登录令牌",example = "SAD45646ASDAD")
    private String token;

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }
}
