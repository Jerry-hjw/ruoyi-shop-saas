package com.ruoyi.model.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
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
 * 资金池对象 erp_capital_pool
 *
 * @author ruoyi
 * @date 2023-02-14
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_capital_pool")
@KeySequence(value = "seq_erp_capital_pool")
public class ErpCapitalPoolPNH implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * 主键id
     */
    @TableId(value = "id")
    @Excel(name = "账户编号",sort = 0)
    private Long id;

    /**
     * 银行编号
     */
    //@Excel(name = "银行编号")
    private Long bankId;


    /**
     * 银行名称
     */
    @TableField(exist = false)
    @Excel(name = "银行名称",sort = 20)
    private String bankName;

    /**
     * 银行账号
     */
    @Excel(name = "银行账号",sort = 40)
    private String accountId;

    /**
     * 币别
     */
    @Excel(name = "币别",sort = 30)
    private String currency;

    /**
     * 针对SGD的移动平均汇率
     */
    @Excel(name = "基于USD汇率",sort = 50)
    private BigDecimal exchangeRate;

    /**
     * 余额
     */
    @Excel(name = "余额",sort = 70)
    private BigDecimal balance;

    /**
     * 账户名称
     */
    @Excel(name = "账户名称",sort = 10)
    private String accountName;

    /**
     * 冻结余额
     */
    @Excel(name = "冻结余额",sort = 80)
    private BigDecimal lockBalance;

    @TableField(exist = false)
    @Excel(name = "总余额",sort = 60)
    private BigDecimal sumBalance;

}
