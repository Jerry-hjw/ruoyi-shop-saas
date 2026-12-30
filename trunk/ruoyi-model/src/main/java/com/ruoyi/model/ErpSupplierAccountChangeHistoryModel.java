package com.ruoyi.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import lombok.Data;
import lombok.ToString;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
@ToString
public class ErpSupplierAccountChangeHistoryModel implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    private Long id;

    /**
     * 供应商账户id
     */
    private Long supplierAccountId;

    /**
     * 供应商账户名称
     */
    @Excel(name = "账户编号")
    private String accountNo;

    /**
     * 流水编号
     */
    @Excel(name = "流水编号")
    private String serialNo;

    /**
     * 供应商账户名称
     */
    @Excel(name = "账户名称")
    private String accountName;

    /**
     * 项目
     */
    @Excel(name = "项目", readConverterExp = "0=交易收款,1=交易退回,2=月结清算")
    private Integer project;

    /**
     * 0 => 可用余额
     */
    private Integer subAccountType;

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
    @Excel(name = "原始单据类型", readConverterExp = "0=清算,1=订单,2=退款,3=内部销售")
    private Integer originalOrderType;

    /**
     * 原始单编号
     */
    @Excel(name = "原始单编号")
    private String originalNo;

    /**
     * 创建时间
     */
    @Excel(name = "创建时间", dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 供应商账户id
     */
    private Long accountId;

    /**
     * 供应商账号类型
     */
    private Integer type;

}
