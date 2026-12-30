package com.ruoyi.shop.model.common;

import lombok.Data;

import java.util.Date;

@Data
public class DynamicSearchModel {

    private Long productAttributeId;

    private String[] dynamicSearchValueArray;

}
