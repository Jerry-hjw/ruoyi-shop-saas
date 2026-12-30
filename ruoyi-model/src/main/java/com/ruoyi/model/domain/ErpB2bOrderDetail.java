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

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 【内部销售详情】对象 erp_b2b_order_detail
 *
 * @author ruoyi
 * @date 2021-09-22
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_b2b_order_detail")
@KeySequence(value = "seq_erp_b2b_order_detail")
public class ErpB2bOrderDetail implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * 主键id
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 内部销售单id
     */
    @Excel(name = "内部销售单id")
    private Long b2bOrderId;

    /**
     * 商品id
     */
    @Excel(name = "商品id")
    private Long productId;

    /**
     * 商品编码
     */
    @Excel(name = "商品编码")
    private String productCode;

    /**
     * 规格id
     */
    @Excel(name = "规格id")
    private Long skuStockId;

    /**
     * 计量单位id
     */
    @Excel(name = "计量单位id")
    private Long unitId;

    /**
     * 成本价
     */
    @Excel(name = "成本价")
    private BigDecimal costPrice;

    /**
     * 内部销售价
     */
    @Excel(name = "内部销售价")
    private BigDecimal price;

    /**
     * 入仓成本价
     */
    @Excel(name = "入仓成本价")
    private BigDecimal inStockCost;
    /**
     * 数量
     */
    @Excel(name = "数量")
    private Integer quantity;

    /**
     * 小计金额
     */
    @Excel(name = "小计金额")
    private BigDecimal totalAmount;
}
