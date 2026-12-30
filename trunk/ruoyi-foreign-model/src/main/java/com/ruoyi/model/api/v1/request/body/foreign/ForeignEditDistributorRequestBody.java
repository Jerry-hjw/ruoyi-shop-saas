package com.ruoyi.model.api.v1.request.body.foreign;

import com.ruoyi.common.annotation.Signature;
import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @description:
 * @author: genlin.Li
 * @create: 2023-04-28 15:10
 **/
@Data
public class ForeignEditDistributorRequestBody  extends RequestBody {


    @Signature
    @ApiModelProperty(value = "status")
    private String status;

    @Signature
    @ApiModelProperty(value = "memberLevelId")
    private Long memberLevelId;

    @Signature
    @ApiModelProperty(value = "updateBy")
    private String updateBy;

    @Signature
    @ApiModelProperty(value = "updateTime")
    private Date updateTime;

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
