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
 * 资金池：转账对象 erp_capital_transfer
 *
 * @author ruoyi
 * @date 2023-02-15
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_capital_transfer")
@KeySequence(value = "seq_erp_capital_transfer")
public class ErpCapitalTransfer implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * id
     */
    @TableId(value = "id")
    @Excel(name = "转账编号",sort = 0)
    private Long id;

    /**
     * 源账号
     */
    //@Excel(name = "源账号")
    private Long fromAccountId;

    /**
     * 到账号
     */
    //@Excel(name = "到账号")
    private Long toAccountId;

    /**
     * 转帐币别
     */
    @Excel(name = "转帐币别",sort = 40)
    private String currency;

    /**
     * 转帐金额
     */
    @Excel(name = "转帐金额",sort = 50)
    private BigDecimal tranferAmount;

    /**
     * 状态：0-创建,1-拒绝,2-成功
     */
    @Excel(name = "状态",readConverterExp = "0=待提交,1=待审批,2=待上传,3=待复核,4=已完成,5=已拒绝,6=已中止",sort = 90)
    private Integer status;

    /**
     * 附言
     */
    @Excel(name = "备注")
    private String remark;

    /**
     * 申请人
     */
    //@Excel(name = "申请人")
    private Long creator;

    /**
     * 申请时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "申请时间 ", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss",sort = 110)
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
    //@Excel(name = "审批人")
    private Long auditor;

    /**
     * 审批时间
     */
    //@Excel(name = "审批时间 ", width = 30, dateFormat = "yyyy-MM-dd")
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
}
