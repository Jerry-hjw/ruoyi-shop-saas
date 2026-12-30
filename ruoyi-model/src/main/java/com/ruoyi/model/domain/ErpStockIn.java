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
 * 【请填写功能名称】对象 erp_stock_in
 *
 * @author ruoyi
 * @date 2021-04-09
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_stock_in")
@KeySequence(value = "seq_erp_stock_in")
public class ErpStockIn implements Serializable {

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
     * 标题
     */
    @Excel(name = "标题")
    private String title;

    /**
     * 进仓单类型:0->采购，1-退货，2-退货，3-自提退仓；
     */
    @Excel(name = "进仓类型：进仓单类型:0->采购，1-退货，2-退货，3-自提退仓")
    private Integer inType;

    /**
     * 进仓时间
     */
    @Excel(name = "进仓时间", width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date inTime;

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
     * 进仓送货单号
     */
    @Excel(name = "进仓送货单号")
    private String deliveryInBillNumber;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 完成时间
     */
    private Date completeTime;

    /**
     * 终端号
     */
    private String terminalNumber;

    /**
     * pos机操作员ID
     */
    private Long posOperator;
    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 从库出仓单id(内部销售进仓记录)
     */
    private Long slaveStockOutId;

    /**
     * 子仓库id
     */
    private Long warehouseSubId;

    /**
     * 内部销售平台ID
     */
    private Long innerPlatformId;

    @TableField(exist = false)
    private Integer type;


}
