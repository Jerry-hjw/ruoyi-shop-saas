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
 * InventoryWarehouseType对象 erp_inventory_warehouse_type
 *
 * @author ruoyi
 * @date 2021-05-07
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_inventory_warehouse_type")
@KeySequence(value = "seq_erp_inventory_warehouse_type")
public class ErpInventoryWarehouseType implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * $column.columnComment
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 仓库类型
     */
    @Excel(name = "仓库类型")
    private Integer warehouseType;

    /**
     * 产品ID
     */
    @Excel(name = "产品ID")
    private Long productId;

    /**
     * 规格ID
     */
    @Excel(name = "规格ID")
    private Long skuStockId;

    /**
     * 库存数量
     */
    @Excel(name = "库存数量")
    private BigDecimal stockQty;

    /**
     * 库存单价
     */
    @Excel(name = "库存单价")
    private BigDecimal unitCost;
}
