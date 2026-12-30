package com.ruoyi.pos.model.request;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;

public class InitPOSRequestBody extends RequestBody {
    @ApiModelProperty(value = "POS机终端号", example = "P001")
    private String terminalNumber;

    @ApiModelProperty(value = "POS机密码", example = "123456")
    private String password;


    public String getTerminalNumber() {
        return terminalNumber;
    }

    public void setTerminalNumber(String terminalNumber) {
        this.terminalNumber = terminalNumber;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

}
