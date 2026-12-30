package com.ruoyi.model;

import com.ruoyi.common.annotation.Excel;
import lombok.Data;
import lombok.ToString;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @program: ErpStockInController.java
 * @description: 资金管理账号金额汇总
 * @author: genlin.Li
 * @create: 2023-03-21 10:46
 **/
@Data
@ToString
public class ErpCapitalPoolSummaryPNHModel implements Serializable {

    /**
     *币种
     */
    @Excel(name = "币种")
    private String currency;


    /**
     *基于SGD汇率
     */
    @Excel(name = "基于USD汇率")
    private BigDecimal exchangeRate;


    /**
     *总金额
     */
    @Excel(name = "冻结余额")
    private BigDecimal sumBalance;

    /**
     *可用金额
     */
    @Excel(name = "可用金额")
    private BigDecimal balance;

    /**
     *冻结金额
     */
    @Excel(name = "冻结余额")
    private BigDecimal lockBalance;


}
