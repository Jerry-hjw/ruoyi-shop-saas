package com.ruoyi.pos.model.response;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class GetMemberProfileByPosResponseBody extends ResponseBody {

    @ApiModelProperty(value = "会员名称", example = "__REDACTED_NAME__")
    private String memberName;

    @ApiModelProperty(value = "会员等级")
    private String memberLevelName;

    @ApiModelProperty(value = "会员等级说明", example = "85折")
    private String memberLevelNote;

    @ApiModelProperty(value = "会员折扣", example = "0.0015")
    private BigDecimal memberDiscountRate;

    @ApiModelProperty(value = "加盟商等级", example = "-1=普通会员；0=初级加盟商；1=高级加盟商；2=区域加盟商；3=省级加盟商")
    private Integer distributorLevelType;

    @ApiModelProperty(value = "是否为月结会员", example = "是否为月结会员：0.否 1.是")
    private Integer isMonthly;

    @ApiModelProperty(value = "积分", example = "100")
    private Long integration;

    @ApiModelProperty(value = "积分抵扣", example = "10")
    private Integer deductionPerAmount;

    @ApiModelProperty(value = "积分抵扣比例", example = "90")
    private Integer maxPercentPerOrder;

    @ApiModelProperty(value = "积分抵扣最小单位", example = "10")
    private Integer  deductionPerUnit;

    @ApiModelProperty(value = "是否可以和优惠券同用", example = "0->不可以；1->可以")
    private Integer couponStatus;
}
