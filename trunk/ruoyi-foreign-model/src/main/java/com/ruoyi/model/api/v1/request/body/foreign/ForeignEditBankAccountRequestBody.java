package com.ruoyi.model.api.v1.request.body.foreign;


import com.ruoyi.common.annotation.Signature;
import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
public class ForeignEditBankAccountRequestBody extends RequestBody {

    /** 手机号码 */
    @Signature
    @ApiModelProperty(value = "手机号码",example = "123456")
    private String phone;

    /** 区号 */
    @Signature
    @ApiModelProperty(value = "区号",example = "86")
    private String areaCode;

    /** 银行卡预留手机号 */
    @Signature
    @ApiModelProperty(value = "bankPhone",example = "银行卡预留手机号")
    private String bankPhone;

    @Signature
    @ApiModelProperty(value = "分销商ID",example = "1")
    private Long distributorId;

    @Signature
    @ApiModelProperty(value = "真实姓名",example = "000000")
    private String accountName;

    @Signature
    @ApiModelProperty(value = "身份证号码",example = "00000000")
    private String identityCard;

    @Signature
    @ApiModelProperty(value = "开户银行",example = "")
    private String bankName;

    @Signature
    @ApiModelProperty(value = "银行卡卡号",example = "000000000")
    private String accountNo;

    @Signature
    @ApiModelProperty(value = "是否默认",example = "0=不是默认,1=是默认")
    private Integer isDefault;
}
