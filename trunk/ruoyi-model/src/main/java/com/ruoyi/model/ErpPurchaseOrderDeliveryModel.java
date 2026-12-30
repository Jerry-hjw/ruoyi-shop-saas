package com.ruoyi.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
public class ErpPurchaseOrderDeliveryModel implements Serializable {


    private Long id;

    /**
     * 采购单ID
     */
    private Long purchaseOrderId;

    /**
     * 标题
     */
    private String title;

    //采购单参考汇率
    private BigDecimal purchaseRate;

    /**
     * 本次汇率
     */
    private BigDecimal exchangeRate;

    /**
     * 供应商id
     */
    //@Excel(name = "供应商id")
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
     * 创建起始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createBeginTime;

    /**
     * 创建结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createEndTime;

    /**
     * 审核起始时间
     */
    //@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date approveBeginTime;

    /**
     * 审核结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date approveEndTime;

    /**
     * 采购单状态:0-已创建，1-已审批，2-已拒绝，3-已完成，4-已取消
     */
    private Integer status;

    /**
     * 创建人
     */
    private Long createBy;

    /**
     * 审批人
     */
    private Long approveBy;

    //审核状态
    private Integer approveStatus;


    private List<ErpPurchaseOrderDeliveryDetailModel> erpPurchaseOrderDeliveryDetailList;
    private String purchaseOrderDetailListJson;

    /**
     * 附件
     */
    private String attachmentPath;


}
