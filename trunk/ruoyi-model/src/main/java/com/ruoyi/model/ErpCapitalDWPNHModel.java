package com.ruoyi.model;


import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.model.domain.ErpCapitalDWPNH;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
public class ErpCapitalDWPNHModel extends ErpCapitalDWPNH implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * 账号名称
     */
    @Excel(name = "账号名称",sort = 10)
    private String accountName;

    @Excel(name = "银行账号",sort = 30)
    private String accountNo;

    private Long bankId;

    private BigDecimal balance;

    /**
     * 银行名称
     */
    @Excel(name = "银行名称",sort = 20)
    private String bankName;

    // 审核状态 1-- 审核通过 ,2--拒绝
    private Integer approveStatus;

    @Excel(name = "申请人",sort = 70)
    private String creatorName;

    private String approveName;

    private String executorName;

    private String auditorName;



    //settleDay
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date settleDayBegin;

    /** 创建结束时间 */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date settleDayEnd;



    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTimeBegin;

    /** 创建结束时间 */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTimeEnd;


    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date approveTimeBegin;

    /** 创建结束时间 */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date approveTimeEnd;


    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date auditTimeBegin;

    /** 创建结束时间 */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date auditTimeEnd;


}
