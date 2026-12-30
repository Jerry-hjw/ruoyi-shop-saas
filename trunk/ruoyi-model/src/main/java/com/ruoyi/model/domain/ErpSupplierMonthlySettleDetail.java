package com.ruoyi.model.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 【请填写功能名称】对象 erp_supplier_monthly_settle_detail
 *
 * @author ruoyi
 * @date 2021-10-22
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_supplier_monthly_settle_detail")
@KeySequence(value = "seq_erp_supplier_monthly_settle_detail")
public class ErpSupplierMonthlySettleDetail implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @TableId(value = "id")
    private Long id;

    /**
     * $column.columnComment
     */
    @Excel(name = "${comment}", readConverterExp = "$column.readConverterExp()")
    private Long supplierMonthlySettleId;

    /**
     * $column.columnComment
     */
    @Excel(name = "${comment}", readConverterExp = "$column.readConverterExp()")
    private Long orderId;

    /**
     * $column.columnComment
     */
    @Excel(name = "${comment}", readConverterExp = "$column.readConverterExp()")
    private Long supplierId;

    private Long productId;

    private Long skuStockId;

    /**
     * 商品进货价格
     */
    @Excel(name = "商品进货价格")
    private BigDecimal inPrice;

    /**
     * 税费
     */
    @Excel(name = "税费")
    private BigDecimal tax;

    /**
     * 抵付金额
     */
    @Excel(name = "抵付金额")
    private BigDecimal offsetAmount;

    /**
     * 是否现场出库，0-NO，1 YES
     */
    @Excel(name = "是否现场出库，0-NO，1 YES")
    private Long isOutStockImmediately;

    /**
     * 操作类型
     */
    @Excel(name = "操作类型")
    private Integer operateType;

    /**
     * 是否上报成功，0-NO，1 YES
     */
    @Excel(name = "是否上报成功，0-NO，1 YES")
    private Long isApplySuccess;

    /**
     * 上报时间
     */
    @Excel(name = "上报时间", width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date applyTime;

    private Long warehouseProductsId;

    /**
     * 会员价
     */
    private BigDecimal productPrice;

    /**
     * 清算金额
     */
    private BigDecimal settleAmount;

    private Long combineWarehouseProductsId;

}
