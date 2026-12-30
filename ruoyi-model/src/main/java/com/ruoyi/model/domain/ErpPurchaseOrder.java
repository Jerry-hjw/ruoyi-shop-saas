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
 * 【采购单】对象 erp_purchase_order
 *
 * @author ruoyi
 * @date 2021-10-28
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_purchase_order")
@KeySequence(value = "seq_erp_purchase_order")
public class ErpPurchaseOrder implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * 主键id
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 标题
     */
    @Excel(name = "标题")
    private String title;

    /**
     * 供应商id
     */
    @Excel(name = "供应商id")
    private Long supplierId;

    /**
     * 采购单编号
     */
    @Excel(name = "原始采购单编号")
    private String purchaseOrderSn;

    /**
     * 操作人（sys_user）
     */
    @Excel(name = "操作人", readConverterExp = "s=ys_user")
    private Long creator;

    /**
     * 审核人（sys_user）
     */
    @Excel(name = "审核人", readConverterExp = "s=ys_user")
    private Long approve;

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
    @Excel(name = "状态(0:已创建；1：已审批；2：已拒绝；3：已完成； 4：已取消)")
    private Integer status;

    /**
     * 拒绝理由
     */
    @Excel(name = "拒绝理由")
    private String rejectReason;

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
     * 原供应商
     */
    private String originalSupplier;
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
     * 仓库类型
     */
    private Integer warehouseType;

    //实际支付汇率
    private BigDecimal actualExchangeRate;

    private Integer payStatus;

    private String attachmentPath;
    /**
     * 0-整单折扣， 1-单品折扣
     */
    private Integer discountType;

    /**
     * 是否完成送货 0---未完成 1--已完成
     */
    private Integer isFinish;

    /**
     * 手续费
     */
    private BigDecimal fee;

    /**
     * 已付港币金额
     */
    private BigDecimal payedAmountHkd;

    /**
     * 订单金额
     */
    private BigDecimal totalAmount;

    /**
     * 折扣金额
     */
    private BigDecimal discountAmount;

    /**
     * 应付金额
     */
    private BigDecimal payableAmount;

    /**
     * 已付金额
     */
    private BigDecimal payedAmount;

    /**
     * 汇兑损益
     */
    private BigDecimal exchangeGl;





}
