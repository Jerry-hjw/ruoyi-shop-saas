package com.ruoyi.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
public class ErpPurchaseOrderModel {
    /**
     * 主键id
     */
    private Long id;

    /**
     * 供应商id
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
    @Excel(name = "采购单编号")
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
     * 采购单详细List
     */
    private List<ErpPurchaseOrderDetailModel> purchaseOrderDetailList;
    private String purchaseOrderDetailListJson;

    /**
     * 审核状态
     */
    private Integer approveStatus;

    /**
     * 创建起始时间
     */
    private Date createBeginTime;

    /**
     * 创建结束时间
     */
    private Date createEndTime;

    /**
     * 审核起始时间
     */
    private Date approveBeginTime;

    /**
     * 审核结束时间
     */
    private Date approveEndTime;

    /**
     * 完成起始时间
     */
    private Date completeBeginTime;

    /**
     * 完成结束时间
     */
    private Date completeEndTime;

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
     * 折扣类型
     */
    private Integer discountType;

    /**
     * 折扣百分比
     */
    private BigDecimal discountPercentage;

    /**
     * 仓库类型
     */
    private Integer warehouseType;

    private Integer payStatus;

    private Integer[] payStatusList;

    private BigDecimal actualExchangeRate;

    private Integer queryStatus;

    private Integer queryType;

    private String attachmentPath;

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
