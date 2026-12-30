package com.ruoyi.shop.model;

import lombok.Data;

import java.util.List;

@Data
public class ShopRuleModel {

    private Long id;

    private String minAmount;

    private String maxAmount;

    private String amountFee;

    private List<ShopCityModel> cityList;

    private boolean isSort = false;

}
