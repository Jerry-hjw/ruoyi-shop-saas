package com.ruoyi.shop.model;

import lombok.Data;

import java.math.BigDecimal;
@Data
public class ReturnAgentProfit {
    private BigDecimal agentProfit;
    private BigDecimal distributorAmount;
    private BigDecimal franchiseAmount;
}
