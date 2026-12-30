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
 * 库存对象 erp_inventory
 *
 * @author ruoyi
 * @date 2021-04-13
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_inventory")
@KeySequence(value = "seq_erp_inventory")
public class ErpInventory implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 商品类型 0：单品 1：套装
     */
    @Excel(name = "商品类型", sort = 150, readConverterExp = "0=单品,1=套装")
    private Integer productType;
    /**
     * 商品id
     */
    @Excel(name = "商品编号", sort = 151)
    private Long productId;
    /**
     * 库存数
     */
    @Excel(name = "可用库存", sort = 70)
    private Integer stockQuantity;
    /**
     * 冻结数
     */
    @Excel(name = "冻结库存", sort = 80)
    private Integer lockQuantity;
    /**
     * 上次盘点数
     */
    @Excel(name = "上次盘点数", sort = 110)
    private Integer lastCheckQuantity;
    /**
     * 单位价格
     */
    @Excel(name = "成本价", sort = 118)
    private BigDecimal unitCost;
    /**
     * $column.columnComment
     */
    @TableId(value = "id")
    private Long id;
    /**
     * 仓库id
     */
    private Long warehouseId;
    /**
     * 规格id
     */
    private Long skuStockId;
    /**
     * 上次盘点数（冻结）
     */
    private Integer lastCheckLockQuantity;
    /**
     * 单位id
     */
    private Long unitId;
    /**
     * 组装库存数
     */
    private Integer constituteQuantity;
    /**
     * 上次盘点数（组装）
     */
    private Integer lastCheckConstituteQuantity;
    /**
     * 销售库存
     */
    private Integer salesInventory;
    /**
     * 采购数
     */
    private Integer purchaseQuantity;
    /**
     * 在途数
     */
    private Integer deliveryQuantity;

    public ErpInventory(Long warehouseId, Long productId, Long skuStockId, Long unitId, Integer productType) {
        this.productType = productType;
        this.productId = productId;
        this.warehouseId = warehouseId;
        this.skuStockId = skuStockId;
        this.unitId = unitId;
        this.id = null;
        this.stockQuantity = 0;
        this.lockQuantity = 0;
        this.constituteQuantity = 0;
        this.unitCost = BigDecimal.ZERO;
        this.lastCheckConstituteQuantity = 0;
        this.lastCheckQuantity = 0;
        this.lastCheckLockQuantity = 0;
        this.purchaseQuantity = 0;
        this.deliveryQuantity = 0;
    }

}
