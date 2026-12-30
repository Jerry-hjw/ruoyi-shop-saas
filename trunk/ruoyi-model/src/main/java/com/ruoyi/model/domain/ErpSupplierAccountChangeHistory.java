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
import java.util.Date;

/**
 * 【供应商账号流水】对象 erp_supplier_account_change_history
 *
 * @author ruoyi
 * @date 2021-09-16
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_supplier_account_change_history")
@KeySequence(value = "seq_erp_supplier_account_change_history")
public class ErpSupplierAccountChangeHistory implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * 主键id
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 供应商账户id
     */
    @Excel(name = "供应商账户id")
    private Long supplierAccountId;

    /**
     * 流水编号
     */
    @Excel(name = "流水编号")
    private String serialNo;

    /**
     * 0 => 可用余额
     */
    @Excel(name = "子账户类型")
    private Integer subAccountType;

    /**
     * 项目
     */
    @Excel(name = "项目")
    private Integer project;

    /**
     * 变动前金额
     */
    @Excel(name = "变动前金额")
    private BigDecimal beforeChangeAmount;

    /**
     * 存入金额
     */
    @Excel(name = "存入金额")
    private BigDecimal depositedAmount;

    /**
     * 支出金额
     */
    @Excel(name = "支出金额")
    private BigDecimal withdrawalAmount;

    /**
     * 变动后金额
     */
    @Excel(name = "变动后金额")
    private BigDecimal afterChangeAmount;

    /**
     * 原始单据类型
     */
    @Excel(name = "原始单据类型")
    private Integer originalOrderType;

    /**
     * 原始单编号
     */
    @Excel(name = "原始单编号")
    private String originalNo;

    /**
     * 创建时间
     */
    private Date createTime;
}
