package com.ruoyi.shop.model.activity;


import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class ProductDetailModel {

    private Long id;

    private Integer warehouseType;

    private String pic;

    private String name;

    private String subTitle;

    private String detailMobileHtml;

    private String detailHtml;

    private BigDecimal price;

    private BigDecimal originalPrice;

    private Long stock;

    private Long brandId;

    private String brandName;

    private String brandPic;

    private Integer specType;

    private Integer limitCount;

    private Date endTime;

    private Long rateTemplateId;

    private Integer productType;

    /** 计量单位ID */
    private Long erpUnitId;

    /** 分配总库存 */
    private Integer count;

    private String albumPics;

}
