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
 * 【采购单】对象 erp_purchase_order_payment
 *
 * @author ruoyi
 * @date 2021-10-28
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_purchase_order_payment")
@KeySequence(value = "seq_erp_purchase_order_payment")
public class ErpPurchaseOrderPayment implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 供应商id
     */
    @Excel(name = "采购单编号")
    private Long purchaseOrderId;

    /**
     * 采购单类型
     */
    @Excel(name = "采购单类型",sort = 1)
    private Integer orderType;

    /**
     * 币种
     */
    @Excel(name = "币种")
    private String currency;

    /**
     * 汇率
     */
    @Excel(name = "汇率")
    private BigDecimal exchangeRate;

    /**
     * 默认付款金额
     */
    @Excel(name = "默认付款金额（港币/人民币）")
    private BigDecimal defaultAmount;

    /**
     * 汇率
     */
    @Excel(name = "付款金额（采购单采购的币种金额）")
    private BigDecimal amount;

    /**
     * 操作人（sys_user）
     */
    @Excel(name = "申请人", readConverterExp = "s=ys_user")
    private Long creator;

    /**
     * 审核人（sys_user）
     */
    @Excel(name = "审核人", readConverterExp = "s=ys_user")
    private Long approver;

    /**
     * 审核时间
     */
    @Excel(name = "审核时间", width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date approveTime;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 状态
     */
    @Excel(name = "状态(0:待付款；1：付款中；2：付款完成；3：已取消；)")
    private Integer status;

    /**
     * 附言
     */
    @Excel(name = "附言")
    private String remark;

    /**
     * 完成时间
     */
    @Excel(name = "完成时间", width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date completeTime;

    /**
     * 付款凭证
     */
    private String payCertificate;

}
