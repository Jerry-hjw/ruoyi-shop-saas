package com.ruoyi.model;


import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.model.domain.ErpCapitalTransfer;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
public class ErpCapitalTransferModel extends ErpCapitalTransfer implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * 账号名称
     */
    @Excel(name = "转出账号名称",sort = 10)
    private String fromAccountName;

    @Excel(name = "转出银行账号",sort = 30)
    private String fromAccountNo;


    /**
     * 账号名称
     */
    @Excel(name = "转入账号名称",sort = 60)
    private String toAccountName;

    @Excel(name = "转入银行账号",sort = 80)
    private String toAccountNo;

    /**
     * 银行名称
     */
    @Excel(name = "转出银行名称",sort = 20)
    private String fromBankName;

    /**
     * 银行名称
     */
    @Excel(name = "转入银行名称",sort = 70)
    private String toBankName;

    private Long fromBankId;

    private Long toBankId;

    private BigDecimal fromBalance;

    private BigDecimal toBalance;

    @Excel(name = "申请人",sort = 100)
    private String creatorName;

    private String approveName;

    private String executorName;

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

}
