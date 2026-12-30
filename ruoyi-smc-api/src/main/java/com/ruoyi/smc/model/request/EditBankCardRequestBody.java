package com.ruoyi.smc.model.request;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class EditBankCardRequestBody extends RequestBody {

    @ApiModelProperty(value = "ID",example = "100", required = true)
    private Long Id;

    @ApiModelProperty(value = "身份证号",example = "441212121212", required = true)
    private String identityId;

    @ApiModelProperty(value = "开会银行名称",example = "中国银行", required = true)
    private String bankName;

    @ApiModelProperty(value = "银行卡卡号",example = "626666666", required = true)
    private String accountNo;

    @ApiModelProperty(value = "预留手机号",example = "10086", required = true)
    private String phone;

}
