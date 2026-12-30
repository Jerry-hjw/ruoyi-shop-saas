package com.ruoyi.shop.model;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class DistributorCommissionModel {
    /**
     * 一级分销商/加盟商所得佣金
     */
    private BigDecimal agentProfit;

    /**
     * 二级分销商所得佣金
     */
    private BigDecimal secondAgentProfit;
}
