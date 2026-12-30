package com.ruoyi.shop.model.api.request.body.umf;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import com.umf.api.payments.enums.BankType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class UmfExecutePaymentRequestBody extends RequestBody {
    @ApiModelProperty(value = "订单id")
    private Long id;

    @ApiModelProperty(value = "银行卡类型")
    private BankType bankType;

    @ApiModelProperty(value = "银行信息")
    private String bank;

    @ApiModelProperty(value = "银行卡卡号")
    private String bankCard;

    @ApiModelProperty(value = "手机号")
    private String mobile;

    @ApiModelProperty(value = "短信验证码")
    private String smsCode;

    @ApiModelProperty(value = "有效期")
    private String validDate;

    @ApiModelProperty(value = "cvv2")
    private String cvv2;

    @ApiModelProperty(value = "持卡人姓名")
    private String payerName;

    @ApiModelProperty(value = "身份证号码")
    private String citizenIdNumber;

}
