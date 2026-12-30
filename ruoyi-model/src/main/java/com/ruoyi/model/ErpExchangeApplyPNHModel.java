package com.ruoyi.model;


import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.model.domain.ErpExchangeApplyPNH;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
public class ErpExchangeApplyPNHModel extends ErpExchangeApplyPNH implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * 账号名称
     */
    @Excel(name="换出账号名称",sort = 10)
    private String fromAccountName;


    private String fromAccountNo;

    /**
     * 账号名称
     */
    @Excel(name="换入账号名称",sort = 30)
    private String toAccountName;

    private String toAccountNo;

    /**
     * 银行名称
     */
    private String fromBankName;

    @Excel(name="USD金额",sort = 120)
    private BigDecimal exchangeAmountHKD;

    /**
     * 银行名称
     */
    private String toBankName;

    private Long fromBankId;

    private Long toBankId;

    private BigDecimal fromBalance;

    private BigDecimal toBalance;

    @Excel(name="换入账号名称",sort = 140)
    private String creatorName;

    private String approveName;

    private String exchangeOperateName;

    private String auditorName;


    // 审核状态 1-- 审核通过 ,2--拒绝
    private Integer approveStatus;


    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTimeBegin;

    /**
     * 创建结束时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTimeEnd;


    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date approveTimeBegin;

    /**
     * 创建结束时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date approveTimeEnd;


    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date auditTimeBegin;

    /**
     * 创建结束时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date auditTimeEnd;


    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date exchangeTimeBegin;

    /**
     * 创建结束时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date exchangeTimeEnd;
}
