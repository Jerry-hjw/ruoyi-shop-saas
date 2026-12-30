package com.ruoyi.model.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.annotation.Excel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/**
 * @author ligenlin
 * @create 2022-05:16-11:22
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_quotation_product")
@KeySequence(value = "seq_erp_quotation_product")
public class ErpQuotationProduct {

    @TableId("id")
    private Long id;

    @Excel(name = "报价单id")
    private Long quotationId;

    @Excel(name = "商品id")
    private Long productId;

    @Excel(name = "商品规格ID")
    private Long skuStockId;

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
