package com.ruoyi.shop.model;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CommissionModel {

    private Long id;

    private String distributorCode;

    private BigDecimal frozenBalance;

    private BigDecimal availableBalance;

    private Long memberId;

    private Long franchiseeId;

}
