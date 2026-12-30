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
 * 【供应商账号】对象 erp_supplier_account
 *
 * @author ruoyi
 * @date 2021-09-16
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_supplier_account")
@KeySequence(value = "seq_erp_supplier_account")
public class ErpSupplierAccount implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * 主键id
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 账号名称
     */
    @Excel(name = "账号名称")
    private String name;

    /**
     * 账号编号
     */
    @Excel(name = "账号编号")
    private String accountNo;

    /**
     * 可用余额
     */
    @Excel(name = "可用余额")
    private BigDecimal availableBalance;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 供应商id
     */
    @Excel(name = "供应商id")
    private Long supplierId;
}
