package com.ruoyi.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class B2bOrderModel {

    private Long id;

    /**
     * 内部销售单id
     */
    private Long b2bOrderId;

    /**
     * 仓库id
     */
    @Excel(name = "仓库id")
    private Long warehouseId;

    /**
     * 仓库
     */
    private String warehouseName;

    /**
     * 客户id
     */
    private Long customerId;

    /**
     * 客户名称
     */
    private String customerName;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 操作人(sys_user)
     */
    @Excel(name = "操作人(sys_user)")
    private Long creator;

    /**
     * 审核人(sys_user)
     */
    @Excel(name = "审核人(sys_user)")
    private Long approve;

    /**
     * 审核时间
     */
    @Excel(name = "审核时间", width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date approveTime;

    /**
     * 复核人(sys_user)
     */
    @Excel(name = "复核人(sys_user)")
    private Long reChecker;

    /**
     * 复核时间
     */
    @Excel(name = "复核时间", width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date reCheckTime;

    /**
     * 支付方式
     */
    @Excel(name = "支付方式")
    private Integer paymentType;

    /**
     * 状态(0:已创建，1:已审批，2:已拒绝，3:已完成)
     */
    @Excel(name = "状态(0:已创建，1:已审批，2:已拒绝，3:已完成)")
    private Integer status;

    private List<Integer> statusList;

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
     * 完成时间
     */
    @Excel(name = "完成时间", width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date completeTime;

    private List<B2bOrderDetailModel> b2bOrderDetailModelList;

    private String b2bOrder;

    private Date createBeginTime;

    private Date createEndTime;

    private Date approveBeginTime;

    private Date approveEndTime;

    /**
     * 内部销售单出仓状态
     */
    private Integer stockOutStatus;

    /**
     * 到平台id
     */
    @Excel(name = "平台id")
    private Long toPlatformId;

    private String toPlatformName;
    /**
     * 从平台id
     */
    private Long fromPlatformId;

    /**
     * 子仓库
     */
    private Long warehouseSubId;

    /**
     * 子仓库
     */
    private String warehouseSubName;

    /**
     * 是否完成出仓 0-- 未完成 1-- 已完成
     */
    private Integer isStockOut;

    /**
     * 进仓单状态 0-- 为创建 1-- 已创建 2--已完成
     */
    private Integer stockInStatus;

    /**
     * 到仓库类型 0-- 保税仓 1-- 国内仓 2--海外仓
     */
    private Integer toWarehouseType;

}
