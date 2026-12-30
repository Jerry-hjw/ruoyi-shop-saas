package com.ruoyi.model.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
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
 * 子仓库 库存
 *
 * @author ruoyi
 * @date 2022-06-27
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_sub_inventory")
@KeySequence(value = "seq_erp_sub_inventory")
public class ErpSubInventory implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * $column.columnComment
     */
    private Long id;

    /**
     * 仓库id
     */
    //@Excel(name = "仓库id")
    private Long warehouseId;

    /**
     * 子仓库ID
     */
    //@Excel(name = "子仓库ID")
    private Long warehouseSubId;

    /**
     * 商品id
     */
    @Excel(name = "商品编号", sort = 160)
    private Long productId;

    /**
     * 规格id
     */
    //@Excel(name = "规格id")
    private Long skuStockId;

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
     * $column.columnComment
     */
    @Excel(name = "上次盘点数", sort = 111)
    private Integer lastCheckQuantity;

    /**
     * $column.columnComment
     */
    // @Excel(name = "冻结数")
    private Long unitId;

    /**
     * $column.columnComment
     */
    @Excel(name = "成本价", sort = 115)
    private BigDecimal unitCost;

    /**
     * 商品类型 0：单品 1：套装
     */
    @Excel(name = "商品类型", sort = 150, readConverterExp = "0=单品,1=套装")
    private Integer productType;

    /**
     * $column.columnComment
     */
    //@Excel(name = "上次盘点冻结数")
    private Integer lastCheckLockQuantity;

    /**
     * 库存数（组装）
     */
    //Excel(name = "套数数量")
    private Integer constituteQuantity;

    /**
     * $column.columnComment
     */
    //@Excel(name = "上次盘点数" , readConverterExp = "$column.readConverterExp()")
    private Integer lastCheckConstituteQuantity;

    /**
     * 销售库存
     */
    //@Excel(name = "销售库存")
    private Integer salesInventory;


    public ErpSubInventory(Long warehouseId, Long warehouseSubId, Long productId, Long skuStockId, Long unitId, Integer productType) {
        this.warehouseId = warehouseId;
        this.warehouseSubId = warehouseSubId;
        this.productId = productId;
        this.skuStockId = skuStockId;
        this.unitId = unitId;
        this.productType = productType;
        this.stockQuantity = 0;
        this.lockQuantity = 0;
        this.constituteQuantity = 0;
        this.unitCost = BigDecimal.ZERO;
        this.lastCheckConstituteQuantity = 0;
        this.lastCheckQuantity = 0;
        this.lastCheckLockQuantity = 0;

    }
}
