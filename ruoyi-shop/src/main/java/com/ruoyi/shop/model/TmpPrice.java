package com.ruoyi.shop.model;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class TmpPrice {

    //会员价
    private BigDecimal tmpTotalMemberPrice;

    //初级加盟价格
    private BigDecimal tmpAgentPricePrice;
    //初级加盟获得分成
    private BigDecimal totalAgentPrice;
    //高级加盟价格
    private BigDecimal tmpSecAgentPricePrice;
    //高级加盟获得分成
    private BigDecimal totalSecAgentPrice;
    //区域加盟价格
    private BigDecimal tmpRegionalAgentPricePrice;
    //区域加盟获得分成
    private BigDecimal totalRegionalAgentPrice;
    //省级加盟价格
    private BigDecimal tmpProvincialAgentPricePrice;
    //省级加盟获得分成
    private BigDecimal totalProvincialAgentPrice;
}
