package com.ruoyi.shop.model;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class AmountOfMoney {

    //可提现佣金
    private BigDecimal canWithDrawableCommission;

    //提现待审核
    private BigDecimal withDrawableReviewed;

    //提现佣金
    private BigDecimal withDrawableCommission;

    //待审核
    private Integer toBeReviewed;

    //分销商
    private Integer distributor;
}
