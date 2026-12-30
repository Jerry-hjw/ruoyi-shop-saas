package com.ruoyi.shop.model;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class ShopTemplateModel {

    private Long id;

    private String name;

    private BigDecimal defaultFee;

    private Integer chargeWay;

    List<ShopRuleModel> rule;
}
