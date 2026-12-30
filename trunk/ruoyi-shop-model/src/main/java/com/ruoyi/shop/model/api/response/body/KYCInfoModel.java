package com.ruoyi.shop.model.api.response.body;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
@ApiModel
public class KYCInfoModel {

    /** $column.columnComment */
    @ApiModelProperty(value = "新品ID",example = "1")
    private Long id;

    /** 真实姓名 */
    @ApiModelProperty(value = "真实姓名",example = "__REDACTED_NAME__")
    private String realName;

    /** 身份证号 */
    @ApiModelProperty(value = "身份证号",example = "__REDACTED_ID_CARD__")
    private String cardNumber;

    /** 添加时间 */
    @ApiModelProperty(value = "添加时间",example = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /** 是否默认 0不是，1是 */
    @ApiModelProperty(value = "是否为默认",example = "0不是，1是")
    private Integer defaultSelected;

    /** 会员id */
    @ApiModelProperty(value = "会员id",example = "会员id")
    private Long memberId;

    private String bankAccount;

    private Integer bankType;

    private String bankName;

}
