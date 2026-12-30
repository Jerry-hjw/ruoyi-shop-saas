package com.ruoyi.shop.model.api.request.body.umf;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class KycModel {

    @ApiModelProperty(value = "orderId")
    private Long orderId;

    @ApiModelProperty(value = "仓库类型")
    private Integer warehouseType;

    @ApiModelProperty(value = "KYCId")
    private Long id;

    @ApiModelProperty(value = "银行卡类型")
    private String bankCardType;

    @ApiModelProperty(value = "银行卡代码")
    private String bankCode;

    @ApiModelProperty(value = "银行卡号")
    private String bankAccount;

    @ApiModelProperty(value = "持卡人")
    private String realName;

    @ApiModelProperty(value = "证件号码")
    private String cardNumber;

    @ApiModelProperty(value = "银行卡名称")
    private String bankName;

    @ApiModelProperty("证件类型")
    private Integer cardType;

    @ApiModelProperty("绑定的银行卡数")
    private Integer cardSize;

}
