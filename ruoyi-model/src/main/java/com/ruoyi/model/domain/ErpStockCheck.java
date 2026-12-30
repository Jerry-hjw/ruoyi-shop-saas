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
 * 盘点单对象 erp_stock_check
 *
 * @author ruoyi
 * @date 2021-04-14
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_stock_check")
@KeySequence(value = "seq_erp_stock_check")
public class ErpStockCheck implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * 盘点单ID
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
     * 盘点时间
     */
    @Excel(name = "盘点时间", width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date checkTime;

    /**
     * 操作人（sys_user）
     */
    @Excel(name = "操作人", readConverterExp = "s=ys_user")
    private Long creator;

    /**
     * 审核时间
     */
    @Excel(name = "审核时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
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
     * 拒绝理由（由审核人填写）
     */
    @Excel(name = "拒绝理由", readConverterExp = "由=审核人填写")
    private String rejectReason;

    /**
     * 附言（由操作人填写）
     */
    @Excel(name = "附言", readConverterExp = "由=操作人填写")
    private String remark;

    /**
     * 调节单id
     */
    @Excel(name = "调节单id")
    private Long adjustId;

    /**
     * 盘点完成时间
     */
    @Excel(name = "盘点完成时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date checkCompletedTime;

    private Long operator;

    private Long terminalNumberId;

}
