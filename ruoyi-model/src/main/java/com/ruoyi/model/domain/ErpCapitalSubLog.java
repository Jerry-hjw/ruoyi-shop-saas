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
 * 资金池:子流水对象 erp_capital_sub_log
 *
 * @author ruoyi
 * @date 2023-02-15
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_capital_sub_log")
@KeySequence(value = "seq_erp_capital_sub_log")
public class ErpCapitalSubLog implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * id
     */
    @TableId(value = "id")
    @Excel(name = "流水编号",sort = 0)
    private Long id;

    /**
     * 账号
     */
    //@Excel(name = "账号")
    private Long accountId;

    @TableField(exist = false)
    @Excel(name = "账号名称",sort = 10)
    private String accountName;

    /**
     * 创建时间
     */
    @Excel(name = "创建时间 ", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date settleDay;

    /**
     * 原始单类型 1.资金存款/提现单,2.转账,3.汇款,4.换汇
     */
    @Excel(name = "原始单类型",sort = 100,readConverterExp="1=资金存入单,2=资金提现单,3=资金转账单,4=资金换汇单,5=采购汇款单")
    private Integer sourceType;

    /**
     * 原始单编号
     */
    @Excel(name = "原始单编号",sort = 110)
    private Long sourceId;

    /**
     * 币别
     */
    @Excel(name = "币别",sort = 20)
    private String currency;

    /**
     * 变动之前的金额
     */
    @Excel(name = "变动前金额",sort = 60)
    private BigDecimal beforeCa;

    /**
     * 支出金额
     */
    @Excel(name = "支出金额",sort = 80)
    private BigDecimal credit;

    /**
     * 存入金额
     */
    @Excel(name = "存入金额",sort = 70)
    private BigDecimal debit;

    /**
     * 变动之后的金额
     */
    @Excel(name = "变动后金额",sort = 90)
    private BigDecimal afterCa;

    /**
     * 附言
     */
    //@Excel(name = "附言")
    private String remark;

    /**
     * 用途：
     */
    @Excel(name = "项目",sort = 50,readConverterExp="1=资金存入,2=资金提现,3=资金转账汇出,4=资金转账汇入,5=资金换汇汇出,6=资金换汇汇入,7=采购汇款汇出,8=汇款手续费,9=资金冻结,10=资金解冻")
    private Integer itemType;

    /**
     * 余额类型：1-可用余额,2-冻结余额
     */
    @Excel(name = "子账户类型",sort = 40,readConverterExp="1=可用余额,2=冻结余额")
    private Integer subAccount;
}
