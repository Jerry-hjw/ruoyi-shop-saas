package com.ruoyi.pos.model.request;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
@ApiModel("提货登录")
public class LoginRequestBody extends RequestBody {
    @ApiModelProperty(value = "POS机终端号", required = true, example = "P001")
    private String terminalNumber;

    @ApiModelProperty(value = "账号", example = "952700")
    private String account;

    @ApiModelProperty(value = "密码", example = "123456")
    private String password;

    public String getAccount() {
        return account;
    }

    public String getTerminalNumber() {
        return terminalNumber;
    }

    public void setTerminalNumber(String terminalNumber) {
        this.terminalNumber = terminalNumber;
    }

    public void setAccount(String account) {
        this.account = account;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
