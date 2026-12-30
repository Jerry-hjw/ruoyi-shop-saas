package com.ruoyi.smc.model.request;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class WithdrawalRequestBody extends RequestBody {

    @ApiModelProperty(value = "银行名称", example = "xxx", required = true)
    private String bankName;

    @ApiModelProperty(value = "银行卡号", example = "xxx", required = true)
    private String bankCardNO;

    @ApiModelProperty(value = "身份证号", example = "xxx", required = true)
    private String idCardNO;

    @ApiModelProperty(value = "提现金额", example = "100", required = true)
    private BigDecimal withdrawalAmount;

}
