package com.ruoyi.model;

import com.baomidou.mybatisplus.annotation.KeySequence;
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
 * 【供应商月结报表详情】对象 erp_supplier_monthly_settle_detail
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
public class ErpSupplierMonthlySettleDetailModel implements Serializable {

    private static final long serialVersionUID = 1L;

    @Excel(name = "供应商编号")
    private Long supplierId;

    @Excel(name = "供应商名称")
    private String supplierName;

    @Excel(name = "月结单号")
    private String settleSn;

    /**
     * 订单号
     */
    @Excel(name = "订单号")
    private String orderSn;

    /**
     * 酒微仓公仓编号
     */
    @Excel(name = "酒微仓公仓编号")
    private String productSn;

    /**
     * 酒微仓公仓编号
     */
    @Excel(name = "酒微仓公仓编号")
    private String productCode;

    /**
     * 商品名称
     */
    @Excel(name = "商品名称")
    private String productName;

    /**
     * 规格名称
     */
    @Excel(name = "规格名称")
    private String skuName;

    /**
     * 商品单价
     */
    @Excel(name = "商品单价")
    private BigDecimal inPrice;

    /**
     * 销售数量
     */
    @Excel(name = "销售数量", defaultValue = "1")
    private Integer saleQuantity;

    /**
     * 总金额
     */
    @Excel(name = "总金额")
    private BigDecimal totalInPrice;

    /**
     * 订单时间
     */
    @Excel(name = "订单时间", dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date receiveTime;
    private String receiveTimeStr;

    private String nullString;

    /**
     * 零售价
     */
    private BigDecimal productPrice;

    /**
     * 清算金额
     */
    private BigDecimal settleAmount;

    /**
     * 清算月份
     */
    private Integer settleMonth;

}
