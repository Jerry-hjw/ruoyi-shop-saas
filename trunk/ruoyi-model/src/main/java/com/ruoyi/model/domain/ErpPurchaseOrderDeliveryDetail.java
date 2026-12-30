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
 * 【请填写功能名称】对象 erp_purchase_order_delivery_detail
 *
 * @author ruoyi
 * @date 2022-08-17
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_purchase_order_delivery_detail")
@KeySequence(value = "seq_erp_purchase_order_delivery_detail")
public class ErpPurchaseOrderDeliveryDetail implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * $column.columnComment
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 采购送货单ID
     */
    @Excel(name = "采购送货单ID")
    private Long purchaseOrderDeliveryId;

    /**
     * 商品ID
     */
    @Excel(name = "商品ID")
    private Long productId;

    /**
     * 商品规格ID
     */
    @Excel(name = "商品规格ID")
    private Long skuStockId;

    /**
     * 商品单位ID
     */
    @Excel(name = "商品单位ID")
    private Long unitId;

    /**
     * 包装数量
     */
    @Excel(name = "包装数量")
    private Integer packageQty;

    /**
     * 采购数量
     */
    @Excel(name = "采购数量")
    private Integer purchaseQty;

    /**
     * 本次送货数量
     */
    @Excel(name = "本次送货数量")
    private Integer deliveryQty;

    //已进仓数（审批过的）
    private Integer inStockQuantity;

    //成本价
    private BigDecimal unitCost;

    //    @TableField(exist = false)
    //完成进仓数量
    private Long completeQty;
}
