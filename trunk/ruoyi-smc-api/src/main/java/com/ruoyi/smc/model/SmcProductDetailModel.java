package com.ruoyi.smc.model;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class SmcProductDetailModel{

    private Long id;

    private Integer warehouseType;

    private String pic;

    private String albumPics;

    private String name;

    private String subTitle;

    private String detailMobileHtml;

    private BigDecimal price;

    private BigDecimal originalPrice;

    private BigDecimal agentPrice;

    private BigDecimal secAgentPrice;

    private BigDecimal regionalAgentPrice;

    private BigDecimal provincialAgentPrice;

    private Long stock;

    private Integer sale;

    private Long brandId;

    private String brandName;

    private String brandPic;

    private Integer specType;

    private Integer limitCount;

    private Date endTime;

    private Long rateTemplateId;

    private Integer productType;

    /** 分配总库存 */
    private Integer count;

    private Integer isCollection;

    private BigDecimal commission;

    private String unit;

    private Integer combinStock;
}
