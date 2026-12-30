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
 * 采购支付对象 erp_purchase_payment_apply
 *
 * @author ruoyi
 * @date 2023-02-15
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_purchase_payment_apply")
@KeySequence(value = "seq_erp_purchase_payment_apply")
public class ErpPurchasePaymentApply implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * 主键id
     */
    @TableId(value = "id")
    @Excel(name = "付款编号",sort = 0)
    private Long id;

    /**
     * 采购单id
     */
    @Excel(name = "采购单编号",sort = 20)
    private Long purchaseOrderId;

    /**
     * 采购单类型
     */
    @Excel(name = "采购单类型",sort = 1, readConverterExp = "0=采购单,1=内部采购单")
    private Integer orderType;

    /**
     * 本次付款金额
     */
    @Excel(name = "本次付款金额",sort = 50)
    private BigDecimal payAmount;

    /**
     * 币种
     */
    @Excel(name = "币种",sort = 50)
    private String currency;

    /**
     * 采购单付款计划id
     */
    @Excel(name = "付款计划编号",sort = 30)
    private Long paymentPlanId;

    /**
     * 申请人
     */
    private Long creator;

    /**
     * 状态，0待提交，1待审批，2待付款，3已付款 ，4已中止
     */
    @Excel(name = "状态",sort = 10,readConverterExp = "0=待提交,1=待审批,2=待上传,3=待复核,4=已完成,5=已拒绝,6=已中止")
    private Integer status;

    /**
     * 备注
     */
    //@Excel(name = "备注")
    private String remark;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "创建时间", width = 30,sort = 100, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 审批人
     */
    //@Excel(name = "审批人")
    private Long approver;

    /**
     * 审批时间
     */
    //@Excel(name = "审批时间", width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date approveTime;

    /**
     * 出账资金池编号 -- 付款账号
     */
    //@Excel(name = "出账资金池编号")
    private Long capitalPoolId;

    /**
     * 付款时间
     */
    //@Excel(name = "付款时间", width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date paymentTime;

    /**
     * 付款人
     */
    //@Excel(name = "付款人")
    private Long payer;

    /**
     * 付款凭证
     */
    //@Excel(name = "付款凭证")
    private String payCertificate;

    /**
     * 复核时间
     */
    ///@Excel(name = "复核时间", width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date auditTime;

    /**
     * 复核人
     */
    //@Excel(name = "复核人")
    private Long auditor;

    /**
     * 针对HKD的移动平均汇率
     */
    @Excel(name = "基于SGD汇率",sort = 80)
    private BigDecimal exchangeRate;

    /**
     * 港币金额
     */
    @Excel(name = "SGD金额",sort = 70)
    private BigDecimal amountHkd;

    /**
     * 拒绝原因
     */
    //@Excel(name = "拒绝原因")
    private String rejectReason;


    /**
     * 手续费
     */
    @Excel(name = "手续费",sort = 60)
    private BigDecimal fee;
}
