package com.ruoyi.smc.model;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class SmcCommissionModel {

    private Long id;

    private String distributorCode;

    private BigDecimal frozenBalance;

    private BigDecimal availableBalance;

    private Long memberId;

    private Long franchiseeId;
}
