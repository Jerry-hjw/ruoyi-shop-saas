package com.ruoyi.model.api.v1.request.body.foreign;


import com.ruoyi.common.annotation.Signature;
import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
public class ForeignSaveDistributorRequestBody extends RequestBody {

    @Signature
    @ApiModelProperty(value = "phone")
    private String phone;

    @Signature
    @ApiModelProperty(value = "areaCode")
    private String areaCode;

    @Signature
    @ApiModelProperty(value = "name")
    private String name;

    @Signature
    @ApiModelProperty(value = "distributorType")
    private Integer distributorType;

    @Signature
    @ApiModelProperty(value = "companyType")
    private Integer companyType;

    @Signature
    @ApiModelProperty(value = "certificatesPic")
    private Integer certificatesType;

    @Signature
    @ApiModelProperty(value = "certificatesNo")
    private String certificatesNo;

    @Signature
    @ApiModelProperty(value = "certificatesPic")
    private String certificatesPic;

    @Signature
    @ApiModelProperty(value = "certificatesPic")
    private String contactsPerson;

    @Signature
    @ApiModelProperty(value = "certificatesPic")
    private String contactsPhone;

    @Signature
    @ApiModelProperty(value = "certificatesPic")
    private String email;

    @Signature
    @ApiModelProperty(value = "certificatesPic")
    private String identityPicPositive;

    @Signature
    @ApiModelProperty(value = "certificatesPic")
    private String identityPicNegative;

    @Signature
    @ApiModelProperty(value = "createTime")
    private Date createTime;

    @Signature
    @ApiModelProperty(value = "auditStatus")
    private Integer auditStatus;


    //-------------银行卡信息--------------
    @Signature
    @ApiModelProperty(value = "bankName")
    private String bankName;

    @Signature
    @ApiModelProperty(value = "accountNo")
    private String accountNo;

    @Signature
    @ApiModelProperty(value = "accountName")
    private String accountName;
}
