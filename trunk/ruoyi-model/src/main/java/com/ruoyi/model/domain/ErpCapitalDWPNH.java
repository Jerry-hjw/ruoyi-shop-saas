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
 * 资金池：存款/提现单对象 erp_capital_adjust
 *
 * @author ruoyi
 * @date 2023-02-15
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_capital_dw")
@KeySequence(value = "seq_erp_capital_adjust")
public class ErpCapitalDWPNH implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * id
     */
    @TableId(value = "id")
    @Excel(name = "存款编号",sort = 0)
    private Long id;

    /**
     * 发生日期
     */
    //@Excel(name = "发生日期 ", width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date settleDay;

    /**
     * 类型：1.充值,2.提现
     */
    //@Excel(name = "类型：1.充值,2.提现")
    private Integer adjustType;

    /**
     * 账号
     */
    //@Excel(name = "账号")
    private Long accountId;


    /**
     * 币别
     */
    @Excel(name = "币别",sort = 40)
    private String currency;

    /**
     * 本次存款/提现金额
     */
    @Excel(name = "存入金额",sort = 50)
    private BigDecimal amount;

    /**
     * 状态：0-创建,1-拒绝,2-成功
     */
    @Excel(name = "状态",readConverterExp = "0=待提交,1=待审批,2=待上传,3=待复核,4=已完成,5=已拒绝,6=已中止",sort = 70)
    private Integer status;

    /**
     * 附言
     */
    //@Excel(name = "附言")
    private String remark;

    /**
     * 申请人
     */
    //@Excel(name = "申请人")
    private Long creator;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "申请时间 ", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss",sort = 90)
    private Date createTime;

    /**
     * 审批人
     */
    //@Excel(name = "审批人")
    private Long approver;

    /**
     * 审批时间
     */
    //@Excel(name = "审批时间 ", width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date approveTime;


    /**
     * 执行人
     */
    private Long executor;

    /**
     * 执行时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date executionTime;


    /**
     * 审批人
     */
    //@Excel(name = "复核人")
    private Long auditor;

    /**
     * 审批时间
     */
    //@Excel(name = "复核时间 ", width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date auditTime;

    /**
     * 拒绝原因
     */
    //@Excel(name = "拒绝原因")
    private String rejectReason;

    /**
     * 凭证
     */
    //@Excel(name = "凭证")
    private String transferCertificate;

    /**
     * 基于HKD换汇汇率
     */
    @Excel(name = "基于USD汇率",sort = 60)
    private BigDecimal exchangeRateHkd;

    /**
     * 港币金额
     */
    //@Excel(name = "港币金额")
    private BigDecimal amountHkd;

    private String sourceOrderId;
}
