package com.ruoyi.model.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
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
 * 【采购单详细】对象 erp_purchase_order_detail
 *
 * @author ruoyi
 * @date 2021-10-28
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_purchase_order_detail")
@KeySequence(value = "seq_erp_purchase_order_detail")
public class ErpPurchaseOrderDetail implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * 主键id
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 采购单id
     */
    @Excel(name = "采购单id")
    private Long purchaseId;

    /**
     * 商品id
     */
    @Excel(name = "商品id")
    private Long productId;

    /**
     * 规格id
     */
    @Excel(name = "规格id")
    private Long skuStockId;

    /**
     * 采购数量
     */
    @Excel(name = "采购数量")
    private Integer purchaseQuantity;

    /**
     * 折扣价 采购单选择币种的采购价 例如 欧元
     */
    @Excel(name = "折扣价")
    private BigDecimal purchasePrice;

    /**
     * 港币采购价 跟据采购单币种换算成港币的采购价
     */
    @Excel(name = "采购价")
    private BigDecimal price;

    /**
     * 计量单位id
     */
    @Excel(name = "计量单位id")
    private Long unitId;

    /**
     * 剩余数量
     */
    @Excel(name = "剩余数量")
    private Integer remainQuantity;

    /**
     * 已完成数量
     */
    private Integer completeQuantity;

    /**
     * 提货状态（0：未提货；1：已提货）
     */
    private Integer deliveryStatus;

    /**
     * 折扣百分比
     */
    private BigDecimal discountPercentage;

    /**
     * 单支税金
     */
    private BigDecimal tariffAmount;

    //交易单价  换汇后折扣价 例如 港币 HKD
    private BigDecimal transactionPrice;

    //包装数量
    private Integer packingQty;

    //已送货数
    private Integer deliveryQuantity;

    //商品类型 0-- 单品 1--套装
    private Integer productType;

    @TableField(exist = false)
    private BigDecimal lowPurchaseUniPrice;

    @TableField(exist = false)
    private BigDecimal highPurchaseUniPrice;


}
