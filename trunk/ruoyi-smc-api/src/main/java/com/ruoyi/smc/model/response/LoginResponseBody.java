package com.ruoyi.smc.model.response;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class LoginResponseBody extends ResponseBody {

    @ApiModelProperty(value = "登录令牌")
    private String token;

    @ApiModelProperty(value = "区号")
    private String areaCode;

    @ApiModelProperty(value = "手机号")
    private String phone;

    @ApiModelProperty(value = "会员ID")
    private Long memberId;

    @ApiModelProperty(value = "用户名")
    private String userName;

    @ApiModelProperty(value = "头像")
    private String photo;

    @ApiModelProperty(value = "性别",example = "0->未知；1->男；2->女")
    private Integer gender;

    @ApiModelProperty(value = "生日",example = "2020-02-28")
    private String birthday;

    @ApiModelProperty(value = "分销商ID")
    private Long distributorId;

    @ApiModelProperty(value = "分销商名称")
    private String distributorName;

    @ApiModelProperty(value = "加盟商ID")
    private Long franchiseeId;

    @ApiModelProperty(value = "加盟商名称")
    private String franchiseeName;

    @ApiModelProperty(value = "加盟商等级",example = "0==初级加盟商；1==高级加盟商；2==区域加盟商；3==省级加盟商")
    private Integer franchiseeLevel;

    @ApiModelProperty(value = "销售员ID")
    private String promoterId;

    @ApiModelProperty(value = "可用金额", example = "8848.00")
    private BigDecimal availableBalance;

    @ApiModelProperty(value = "冻结金额", example = "8848.00")
    private BigDecimal frozenBalance;

    @ApiModelProperty(value = "推荐码")
    private String recommendCode;

    @ApiModelProperty(value = "境外推荐码")
    private String overseasRecommendCode;

    @ApiModelProperty(value = "上级名称")
    private String superiorName;

    @ApiModelProperty(value = "上级类型（1分销商  2加盟商）")
    private Integer superiorType;

}
