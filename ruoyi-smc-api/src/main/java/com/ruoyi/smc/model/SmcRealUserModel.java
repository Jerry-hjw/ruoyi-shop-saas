package com.ruoyi.smc.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class SmcRealUserModel {//根据不同环境拿到真实的会员信息
    //会员ID
    private Long id;

    private String icon;

    private String userName;

    private Integer gender;

    private String birthday;

    //分销商ID
    private Long distributorId;

    private String distributorName;

    private String distributorCode;

    //分销商一级分成比例
    private BigDecimal shareRatio;

    //加盟商ID
    private Long franchiseeId;

    // 加盟商类型（0==初级加盟商；1==高级加盟商；2==区域加盟商；3==省级加盟商）
    private Integer franchiseeType;

    private String franchiseeName;

    //销售员ID
    private String promoterId;

}
