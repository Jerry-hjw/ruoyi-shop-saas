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
 * 【请填写功能名称】对象 erp_purchase_order_delivery
 *
 * @author ruoyi
 * @date 2022-08-17
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_purchase_order_delivery")
@KeySequence(value = "seq_erp_purchase_order_delivery")
public class ErpPurchaseOrderDelivery implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * $column.columnComment
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 采购单ID
     */
    @Excel(name = "采购单ID")
    private Long purchaseOrderId;

    /**
     * 标题
     */
    @Excel(name = "标题")
    private String title;

    /**
     * 本次汇率
     */
    @Excel(name = "本次汇率")
    private BigDecimal exchangeRate;

    /**
     * 供应商id
     */
    private Long supplierId;

    /**
     * 备注
     */
    @Excel(name = "备注")
    private String remark;

    /**
     * 拒绝理由
     */
    @Excel(name = "拒绝理由")
    private String rejectReason;

    /**
     * 采购单状态:0-已创建，1-已审批，2-已拒绝，3-已完成，4-已取消
     */
    @Excel(name = "采购单状态:0-已创建，1-已审批，2-已拒绝，3-已完成，4-已取消")
    private Integer status;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 创建人
     */
    private Long createBy;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /**
     * 更新人
     */
    private Long updateBy;

    /**
     * 审批时间
     */
    @Excel(name = "审批时间", width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date approveTime;

    /**
     * 审批人
     */
    @Excel(name = "审批人")
    private Long approveBy;

    /**
     * 附件
     */
    private String attachmentPath;
}
