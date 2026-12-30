package com.ruoyi.model.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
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
 * 【供应商月结清算】对象 erp_supplier_monthly_settle
 *
 * @author ruoyi
 * @date 2021-10-21
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_supplier_monthly_settle")
@KeySequence(value = "seq_erp_supplier_monthly_settle")
public class ErpSupplierMonthlySettle implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 清算单编号
     */
    @Excel(name = "清算单编号")
    private String settleSn;

    /**
     * 供应商ID
     */
    @Excel(name = "供应商ID")
    private Long supplierId;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 清算开始时间
     */
    @Excel(name = "清算月份", width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Integer settleMonth;

    /**
     * 总清算金额
     */
    @Excel(name = "总清算金额")
    private BigDecimal settleAmountTotal;

    @TableField(exist = false)
    private String supplierName;

    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date settleTimeBegin;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date settleTimeEnd;

    /**
     * 汇款凭证
     */
    private String remittanceCertificate;

    private String newSettleSn;

}
