package com.ruoyi.model.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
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
 * 计划换汇对象 erp_exchange_apply
 *
 * @author ruoyi
 * @date 2023-02-15
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_exchange_apply")
@KeySequence(value = "seq_erp_exchange_apply")
public class ErpExchangeApplyPNH implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * ID
     */
    @TableId(value = "id")
    @Excel(name = "换汇编号",sort = 0)
    private Long id;

    /**
     * 从账户
     */
//    @Excel(name = "从账户")
    private Long fromAccountId;

    /**
     * 到账户
     */
//    @Excel(name = "到账户")
    private Long toAccountId;

    /**
     * 本次计划换汇汇率
     */
    @Excel(name = "预计汇率",sort = 70)
    private BigDecimal planExchangeRate;

    /**
     * 计划换汇金额
     */
    @Excel(name = "预计换出金额",sort = 50)
    private BigDecimal planExchangeAmountFrom;

    /**
     * 计划换汇金额
     */
    @Excel(name = "预计换入金额",sort = 60)
    private BigDecimal planExchangeAmountTo;

    /**
     * 本次实际换汇汇率
     */
    @Excel(name = "实际汇率",sort = 100)
    private BigDecimal exchangeRate;

    /**
     * 实际换汇金额
     */
    @Excel(name = "实际换出金额",sort = 80)
    private BigDecimal exchangeAmountFrom;

    /**
     * 实际换汇金额
     */
    @Excel(name = "实际换入金额",sort = 90)
    private BigDecimal exchangeAmountTo;

    /**
     * 从币别
     */
    @Excel(name = "换出币种",sort = 20)
    private String currencyFrom;

    /**
     * 到币别
     */
    @Excel(name = "换入币种",sort = 40)
    private String currencyTo;

    /**
     * 基于HKD换汇汇率
     */
    @Excel(name = "基于USD汇率",sort = 110)
    private BigDecimal exchangeRateHkd;

    /**
     * 申请人
     */
    //@Excel(name = "申请人")
    private Long creator;

    /**
     * 申请时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "申请时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss",sort = 150)
    private Date createTime;

    /**
     * 审批人
     */
    //@Excel(name = "审批人")
    private Long approver;

    /**
     * 审批时间
     */
   // @Excel(name = "审批时间", width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date approveTime;



    /**
     * 复核人
     */
//    @Excel(name = "复核人")
    private Long auditor;

    /**
     * 复核时间
     */
    //@Excel(name = "复核时间 ", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date auditTime;


    /**
     * 申请人
     */
    //@Excel(name = "换汇人")
    private Long exchangeOperater;

    /**
     * 创建时间
     */
    //@Excel(name = "换汇时间", width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date exchangeTime;

    /**
     * 付款凭证
     */
    //@Excel(name = "付款凭证")
    private String exchangeCertificate;

    /**
     * 狀態：0-創建,1-拒絕,2-成功
     */
    @Excel(name = "状态",readConverterExp = "0=待提交,1=待审批,2=待上传,3=待复核,4=已完成,5=已拒绝,6=已中止",sort = 130)
    private Integer status;

    /**
     * 备注
     */
    //@Excel(name = "备注")
    private String remark;

    /**
     * 拒絕原因
     */
    //@Excel(name = "拒絕原因")
    private String rejectReason;
}
