package com.ruoyi.model.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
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
 * 调节单对象 erp_stock_adjust
 *
 * @author ruoyi
 * @date 2021-04-14
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_stock_adjust")
@KeySequence(value = "seq_erp_stock_adjust")
public class ErpStockAdjust implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * $column.columnComment
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 仓库ID
     */
    @Excel(name = "仓库ID")
    private Long warehouseId;

    /**
     * 子仓库ID
     */
    @Excel(name = "子仓库ID")
    private Long warehouseSubId;
    /**
     * 调节时间
     */
    @Excel(name = "调节时间", width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date transferTime;

    /**
     * 操作人（sys_user）
     */
    @Excel(name = "操作人", readConverterExp = "s=ys_user")
    private Long creator;

    /**
     * 审核时间
     */
    @Excel(name = "审核时间", width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date approveTime;

    /**
     * 审核人（sys_user）
     */
    @Excel(name = "审核人", readConverterExp = "s=ys_user")
    private Long approver;

    /**
     * 状态：0->创建；1->已批准；2->拒绝；
     */
    @Excel(name = "状态：0->创建；1->已批准；2->拒绝；")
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

    @Excel(name = "调节时间", width = 30, dateFormat = "yyyy-MM-dd")
    @TableField(exist = false)
    private Date inBeginTime;

    @Excel(name = "调节时间", width = 30, dateFormat = "yyyy-MM-dd")
    @TableField(exist = false)
    private Date inEndTime;

    @Excel(name = "审核时间", width = 30, dateFormat = "yyyy-MM-dd")
    @TableField(exist = false)
    private Date approverBeginTime;

    @Excel(name = "审核时间", width = 30, dateFormat = "yyyy-MM-dd")
    @TableField(exist = false)
    private Date approverEndTime;

    /**
     * 操作员ID
     */
    @Excel(name = "操作员ID")
    private Long operator;

    /**
     * 终端编号
     */
    @Excel(name = "终端编号ID")
    private Long terminalNumberId;

    private Long checkId;

}
