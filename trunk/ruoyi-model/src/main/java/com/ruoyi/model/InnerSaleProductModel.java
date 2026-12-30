package com.ruoyi.model;

import lombok.Data;

@Data
public class InnerSaleProductModel {

    private Long productId;
    private Integer specType;
    private String productName;
    private String unitName;
    private String productSn;
    private String productCategory;
    private String productAttributeCategory;
    private Integer isRemovable;
    private Integer isCollection;
    private String brandName;
    private String productRfid;
    private String subTitle;
    private String capacity;
    private String year;
    private Long productAttributeCategoryId;
    private String codeOriginWineryUuid;
    private String codeOriginWineryCode;
    private String codeOriginWineryName;
    private Integer combinStock;
}
