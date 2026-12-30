package com.ruoyi.model;

import com.ruoyi.common.annotation.Excel;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author ligenlin
 * @create 2022-05:15-16:04
 */
@Data
public class ErpQuotationDetailModel implements Serializable {

    /**
     * 主键id
     */
    private Long id;

    @Excel(name = "报价单id")
    private Long quotationId;


    /**
     * 商品id
     */
    @Excel(name = "商品id")
    private Long productId;


    /**
     * 商品名称
     */
    @Excel(name = "商品名称")
    private String productName;

    @Excel(name = "规格Id")
    public Long skuStockId;

    /**
     * 规格
     */
    @Excel(name = "规格")
    private String spData;

    /**
     * 原价
     */
    @Excel(name = "原价")
    private BigDecimal beforePrice;

    /**
     * 报价
     */
    @Excel(name = "报价")
    private BigDecimal price;


}
