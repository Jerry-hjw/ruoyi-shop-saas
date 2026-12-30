package com.ruoyi.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.model.domain.ErpPurchasePaymentApplyPNH;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
public class ErpPurchasePaymentApplyPNHModel extends ErpPurchasePaymentApplyPNH implements Serializable {

    private String capitalPoolNo;

    @Excel(name = "付款账号名称",sort = 40)
    private String capitalPoolName;
    //计划付款金额
    private BigDecimal planAmount;

    //计划付款日期
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date planPayDate;

    //@Excel(name = "状态，0待付款，1申请中，2付款中，3已付款")
    private Integer planStatus;

    private BigDecimal balance;


    /**
     * 申请付款金额
     */
    private BigDecimal applyAmount;

    /**
     * 已付款金额
     */
    private BigDecimal payedAmount;

    /**
     * 待付款金额
     */
    private BigDecimal unPayAmount;

    /**
     * 基于HKD的汇率
     */
    private BigDecimal exchangeHkd;

    @Excel(name = "申请人",sort = 90)
    private String creatorName;

    private String approveName;

    private String payerName;

    private String auditorName;


    // 审核状态 1-- 审核通过 ,2--拒绝
    private Integer approveStatus;

    /**
     * 港币付款金额
     */
    /*private BigDecimal amountHkd;*/

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTimeBegin;

    /**
     * 创建结束时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTimeEnd;


}
