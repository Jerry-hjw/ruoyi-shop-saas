package com.ruoyi.model.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.annotation.Excel.ColumnType;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 盘点单详情对象 erp_stock_check_detail
 *
 * @author ruoyi
 * @date 2021-04-14
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_stock_check_detail")
@KeySequence(value = "seq_erp_stock_check_detail")
public class ErpStockCheckDetail implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * $column.columnComment
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 盘点单id
     */
    private Long stockCheckId;

    /**
     * 商品id
     */
    @Excel(name = "商品编号", sort = 0)
    private Long productId;

    /**
     * 规格id
     */
    private Long skuStockId;

    /**
     * 理论库存数（可用）
     */
    @Excel(name = "理论库存数", sort = 4, cellType = ColumnType.NUMERIC)
    private Integer theoryQuantity;

    /**
     * 实际库存数（可用）
     */
    @Excel(name = "盘点库存数", sort = 5, cellType = ColumnType.NUMERIC)
    private Integer actualQuantity;

    /**
     * 库存差异数（可用）
     */
    @Excel(name = "盘盈盘亏", sort = 6, cellType = ColumnType.NUMERIC)
    private Integer differentlQuantity;

    /**
     * 计量单位id
     */
    private Long unitId;

    /**
     * 附言
     */
    private String remark;

    /**
     * 理论库存数（冻结）
     */
    @Excel(name = "理论库存数（冻结）", sort = 7, cellType = ColumnType.NUMERIC)
    private Integer theoryLockQuantity;

    /**
     * 实际库存数（冻结）
     */
    @Excel(name = "盘点库存数（冻结）", sort = 8, cellType = ColumnType.NUMERIC)
    private Integer actualLockQuantity;

    /**
     * 库存差异数（冻结）
     */
    @Excel(name = "盘盈盘亏（冻结）", sort = 9, cellType = ColumnType.NUMERIC)
    private Integer differentLockQuantity;

    /**
     * 理论库存数（组装）
     */
    @Excel(name = "理论库存数（组装）", sort = 10, cellType = ColumnType.NUMERIC)
    private Integer theoryConstituteQuantity;

    /**
     * 实际库存数（组装）
     */
    @Excel(name = "盘点库存数（组装）", sort = 11, cellType = ColumnType.NUMERIC)
    private Integer actualConstituteQuantity;

    /**
     * 库存差异数（组装）
     */
    @Excel(name = "盘盈盘亏（组装）", sort = 12, cellType = ColumnType.NUMERIC)
    private Integer differentConstituteQuantity;

}
