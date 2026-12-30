package com.ruoyi.model.api.v1.request.body.foreign;

import com.ruoyi.common.annotation.Signature;
import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @description:
 * @author: genlin.Li
 * @create: 2023-04-28 15:10
 **/
@Data
public class ForeignApproveDistributorRequestBody extends RequestBody {


    @Signature
    @ApiModelProperty(value = "name")
    private String name;

    @Signature
    @ApiModelProperty(value = "type")
    private Integer type;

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
    @ApiModelProperty(value = "createBy")
    private String createBy;

    @Signature
    @ApiModelProperty(value = "updateBy")
    private String updateBy;

    @Signature
    @ApiModelProperty(value = "approvedBy")
    private Long approvedBy;

    @Signature
    @ApiModelProperty(value = "auditStatus")
    private Integer auditStatus;

    @Signature
    @ApiModelProperty(value = "auditTime")
    private Date auditTime;

    @Signature
    @ApiModelProperty(value = "distributorCode")
    private String distributorCode;

    @Signature
    @ApiModelProperty(value = "memberLevelId")
    private Long memberLevelId;

    @Signature
    @ApiModelProperty(value = "status")
    private String status;

    /**
     * 会员信息
     */
    @Signature
    @ApiModelProperty(value = "memberPhone")
    private String memberPhone;

    @Signature
    @ApiModelProperty(value = "memberAreaCode")
    private String memberAreaCode;


}
