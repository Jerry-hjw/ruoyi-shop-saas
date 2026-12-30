package com.ruoyi.shop.model.api.response.body.KYCinfo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * 实名验证响应体
 */
@Data
public class GetKYCInfoResponseBody extends ResponseBody {

    /** $column.columnComment */
    @ApiModelProperty(value = "新品ID",example = "1")
    private Long id;

    /** 真实姓名 */
    @ApiModelProperty(value = "真实姓名",example = "__REDACTED_NAME__")
    private String realName;

    /** 身份证号 */
    @ApiModelProperty(value = "身份证号",example = "__REDACTED_ID_CARD__")
    private String cardNumber;

    /** 是否默认 0不是，1是 */
    @ApiModelProperty(value = "是否为默认",example = "0不是，1是")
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
