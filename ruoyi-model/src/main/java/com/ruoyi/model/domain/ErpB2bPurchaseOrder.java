package com.ruoyi.model.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;
import com.ruoyi.common.annotation.Excel;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import java.io.Serializable;
import java.util.Date;
import java.math.BigDecimal;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 【请填写功能名称】对象 erp_b2b_purchase_order
 * 
 * @author ruoyi
 * @date 2023-06-25
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_b2b_purchase_order")
@KeySequence(value = "seq_erp_b2b_purchase_order")
public class ErpB2bPurchaseOrder implements Serializable {

private static final long serialVersionUID=1L;


    /** 主键id */
    @TableId(value = "id")
    private Long id;

    /** 供应商id */
    @Excel(name = "供应商id")
    private Long supplierId;

    /** 采购单编号 */
    @Excel(name = "采购单编号")
    private String purchaseOrderSn;

    /** 操作人（sys_user） */
    @Excel(name = "操作人" , readConverterExp = "s=ys_user")
    private Long creator;

    /** 审核人（sys_user） */
    @Excel(name = "审核人" , readConverterExp = "s=ys_user")
    private Long approve;

    /** 审核时间 */
    @Excel(name = "审核时间" , width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date approveTime;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /** 0:已创建；1：已审批；2：已拒绝；3：已完成； 4：已取消 */
    @Excel(name = "0:已创建；1：已审批；2：已拒绝；3：已完成； 4：已取消")
    private Integer status;

    /** 拒绝理由 */
    @Excel(name = "拒绝理由")
    private String rejectReason;

    /** 附言 */
    @Excel(name = "附言")
    private String remark;

    /** 完成时间 */
    @Excel(name = "完成时间" , width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date completeTime;

    /** 原供应商 */
    private String originalSupplier;

    /** $column.columnComment */
    @Excel(name = "币种")
    private String currency;

    /** $column.columnComment */
    @Excel(name = "汇率")
    private BigDecimal exchangeRate;

    /** 仓库类型(0:保税仓；1：国内仓；2：海外仓) */
    private Integer warehouseType;

    /** $column.columnComment */
    @Excel(name = "标题")
    private String title;

    /** 0【未付款】；1【付款中】；2【付款完成】 */
    private Integer payStatus;

    /** 实际支付汇率 */
    private BigDecimal actualExchangeRate;

    /** 附件 */
    private String attachmentPath;

    /** 手续费 */
    private BigDecimal fee;

    /** 已付金额 */
    private BigDecimal payedAmount;

    /** 订单金额 */
    private BigDecimal totalAmount;

    /** 杂费 */
    private BigDecimal incidentalAmount;

    /** 应付金额 */
    private BigDecimal payableAmount;

    /** 汇兑损益 */
    private BigDecimal exchangeGl;

    /** 杂费附件 */
    private String incidentalAttachmentPath;

    /** 来自平台id */
    private Long fromPlatformId;

    /**
     * 已付港币金额
     */
    private BigDecimal payedAmountHkd;
}
