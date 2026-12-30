package com.ruoyi.model.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;
import com.ruoyi.common.annotation.Excel;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 【请填写功能名称】对象 erp_b2b_purchase_order_detail
 * 
 * @author ruoyi
 * @date 2023-06-25
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_b2b_purchase_order_detail")
@KeySequence(value = "seq_erp_b2b_purchase_order_detail")
public class ErpB2bPurchaseOrderDetail implements Serializable {

private static final long serialVersionUID=1L;


    /** 主键id */
    @TableId(value = "id")
    private Long id;

    /** 采购单id */
    @Excel(name = "采购单id")
    private Long purchaseId;

    /** 商品id */
    @Excel(name = "商品id")
    private Long productId;

    /** 规格id */
    @Excel(name = "规格id")
    private Long skuStockId;

    /** 采购数量 */
    @Excel(name = "采购数量")
    private Integer purchaseQuantity;

    /** 采购价 */
    @Excel(name = "采购价")
    private BigDecimal price;

    /** 计量单位id */
    @Excel(name = "计量单位id")
    private Long unitId;

    /** 单支税金 */
    @Excel(name = "单支税金")
    private BigDecimal tariffAmount;

    /** 包装数量 */
    @Excel(name = "包装数量")
    private Integer packingQty;

    /** 交易单价  换汇后折扣价 例如 港币 HKD */
    @Excel(name = "交易单价  换汇后折扣价 例如 港币 HKD")
    private BigDecimal transactionPrice;

    /** price_temp */
    @Excel(name = "incidentalAmount杂费")
    private BigDecimal incidentalAmount;

    @TableField(exist = false)
    private BigDecimal lowPurchaseUniPrice;

    @TableField(exist = false)
    private BigDecimal highPurchaseUniPrice;
}
