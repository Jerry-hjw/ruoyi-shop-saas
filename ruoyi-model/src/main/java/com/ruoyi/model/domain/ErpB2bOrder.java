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
import java.util.Date;

/**
 * 【内部销售单】对象 erp_b2b_order
 *
 * @author ruoyi
 * @date 2021-09-22
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_b2b_order")
@KeySequence(value = "seq_erp_b2b_order")
public class ErpB2bOrder implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * 主键id
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 仓库id
     */
    @Excel(name = "仓库id")
    private Long warehouseId;

    /**
     * 客户id
     */
    @Excel(name = "客户id")
    private Long customerId;

    /**
     * 创建时间
     */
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
     * 状态(0:已创建，1:已审批，2:已拒绝，4:已完成)
     */
    @Excel(name = "状态(0:已创建，1:已审批，2:已拒绝，4:已完成，5：取消)")
    private Integer status;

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

    /**
     * 操作员id
     */
    @Excel(name = "操作员id")
    private Long operator;

    /**
     * 终端编号id
     */
    @Excel(name = "终端编号id")
    private Long terminalNumberId;

    /**
     * 从库仓库id
     */
    private Long slaveWarehouseId;

    /**
     * 子仓库id
     */
    private Long warehouseSubId;

    /**
     * 是否完成出仓 0-- 未完成 1-- 已完成
     */
    private Integer isStockOut;

    /**
     * 进仓单状态 0-- 未创建 1-- 已创建 2--已完成
     */
    private Integer stockInStatus;

    /**
     * 入平台id
     */
    private Long toPlatformId;

    /**
     * 出平台id
     */
    private Long fromPlatformId;

    /**
     * 入仓库类型
     */
    private Integer toWarehouseType;

}
