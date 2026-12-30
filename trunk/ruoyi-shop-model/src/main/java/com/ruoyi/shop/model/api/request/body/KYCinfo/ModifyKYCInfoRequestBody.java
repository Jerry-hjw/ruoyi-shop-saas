package com.ruoyi.shop.model.api.request.body.KYCinfo;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * KYC 请求体
 */
@Data
public class ModifyKYCInfoRequestBody extends RequestBody {

    /** 真实姓名 */
    @ApiModelProperty(value = "真实姓名",example = "__REDACTED_NAME__")
    private Long id;

    /** 真实姓名 */
    @ApiModelProperty(value = "真实姓名",example = "__REDACTED_NAME__")
    private String realName;

    /** 身份证号 */
    @ApiModelProperty(value = "身份证号",example = "__REDACTED_ID_CARD__")
    private String cardNumber;

    /** 是否默认 */
    @ApiModelProperty(value = "是否默认",example = "0不是，1是")
    private Integer defaultSelected;

    private String identityPicPositive;

    private String identityPicNegative;

    private Integer bankType;

    private String bankName;

    private String bankAccount;

    private Integer cardType;

    private String bankCode;

    private String binInfoId;

    private Long bankInfoId;

    private String bankCardType;
}
